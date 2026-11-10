package com.estateconnect.app.service;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.estateconnect.app.config.JwtUtils;
import com.estateconnect.app.dto.LoginRequest;
import com.estateconnect.app.dto.LoginResponse;
import com.estateconnect.app.dto.RegisterRequest;
import com.estateconnect.app.dto.UserResponse;
import com.estateconnect.app.exceptions.DuplicateUserException;
import com.estateconnect.app.exceptions.InvalidCredentialsException;
import com.estateconnect.app.model.AuthenticationProvider;
import com.estateconnect.app.model.User;
import com.estateconnect.app.model.UserRole;
import com.estateconnect.app.repository.UserRepo;

/**
 * Default implementation of {@link UserService}.
 *
 * <p>Emails are stored trimmed and lower-case, so "A@x.com" and "a@x.com" are
 * the same account. Passwords are stored only as BCrypt hashes. Public
 * registration always creates a USER; only an admin can create another admin
 * (see {@link AdminUserServiceImpl}).</p>
 *
 * <p>Login gives the same "Invalid email or password" message whether the
 * email is unknown or the password is wrong, so the page cannot be used to
 * find out which emails are registered.</p>
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    /**
     * @param userRepo        repository for user accounts
     * @param passwordEncoder BCrypt encoder for hashing and checking passwords
     * @param jwtUtils        creates the login token
     */
    public UserServiceImpl(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder,
            JwtUtils jwtUtils) {

        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse register(RegisterRequest request) {

        String normalizedEmail =
                request.getEmail()
                        .trim()
                        .toLowerCase(Locale.ROOT);

        String normalizedUsername =
                request.getUsername().trim();

        String normalizedMobileNumber =
                request.getMobileNumber().trim();

        LOGGER.debug(
                "Validating local user registration request");

        if (userRepo.existsByEmail(normalizedEmail)) {
            LOGGER.warn(
                    "User registration rejected because email already exists");

            throw new DuplicateUserException(
                    "Email already registered");
        }

        if (userRepo.existsByUsername(normalizedUsername)) {
            LOGGER.warn(
                    "User registration rejected because username already exists");

            throw new DuplicateUserException(
                    "Username already exists");
        }

        User user = new User();

        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setMobileNumber(normalizedMobileNumber);

        /*
         * Every public registration creates a normal USER.
         * ADMIN access can only be granted later by an
         * existing administrator.
         */
        user.setUserRole(UserRole.USER);

        /*
         * This account was created using the application's
         * normal email and password registration process.
         */
        user.setAuthenticationProvider(
                AuthenticationProvider.LOCAL);

        /*
         * Local accounts do not have a Google/OpenID Connect
         * subject identifier.
         */
        user.setIdentityProviderSubject(null);

        /*
         * Only the BCrypt hash is stored in the database.
         */
        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()));

        User savedUser = userRepo.save(user);

        LOGGER.info(
                "Local user registered successfully userId={} role={}",
                savedUser.getUserId(),
                savedUser.getUserRole());

        return createUserResponse(savedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LoginResponse login(LoginRequest request) {

        String normalizedEmail =
                request.getEmail()
                        .trim()
                        .toLowerCase(Locale.ROOT);

        LOGGER.debug(
                "Validating local user login request");

        User user = userRepo.findByEmail(normalizedEmail)
                .orElseThrow(() -> {
                    LOGGER.warn(
                            "Local login rejected because credentials are invalid");

                    return new InvalidCredentialsException(
                            "Invalid email or password");
                });

        /*
         * Google-only accounts do not have a local password.
         * They must authenticate through Google.
         */
        if (user.getAuthenticationProvider()
                == AuthenticationProvider.GOOGLE
                || user.getPassword() == null) {

            LOGGER.warn(
                    "Local login rejected for Google account userId={}",
                    user.getUserId());

            throw new InvalidCredentialsException(
                    "Please sign in using Google");
        }

        boolean passwordMatches =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword());

        if (!passwordMatches) {
            LOGGER.warn(
                    "Local login rejected because credentials are invalid");

            throw new InvalidCredentialsException(
                    "Invalid email or password");
        }

        if (user.getUserRole() == null) {
            LOGGER.error(
                    "User login failed because role is missing userId={}",
                    user.getUserId());

            throw new IllegalStateException(
                    "User role is not configured");
        }

        String token = jwtUtils.generateToken(
                user.getEmail(),
                user.getUserRole().name());

        LOGGER.info(
                "Local user authenticated successfully userId={} role={}",
                user.getUserId(),
                user.getUserRole());

        return new LoginResponse(
                token,
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getUserRole().name());
    }

    /**
     * Copies the fields that are safe to return; the password hash is left out.
     *
     * @param user the saved user
     * @return the response body
     */
    private UserResponse createUserResponse(User user) {

        return new UserResponse(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getUserRole().name(),
                user.getMobileNumber());
    }
}