package com.estateconnect.app.service;

import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estateconnect.app.dto.RegisterRequest;
import com.estateconnect.app.dto.UserResponse;
import com.estateconnect.app.exceptions.DuplicateUserException;
import com.estateconnect.app.exceptions.ResourceNotFoundException;
import com.estateconnect.app.model.User;
import com.estateconnect.app.model.UserRole;
import com.estateconnect.app.repository.UserRepo;

/**
 * Default implementation of {@link AdminUserService}.
 *
 * <p>Holds all database access and rules for admin user management, so
 * the controller only handles HTTP. Errors are thrown as exceptions and
 * turned into HTTP responses by {@code GlobalExceptionHandler}:
 * {@link IllegalArgumentException} becomes 400,
 * {@link ResourceNotFoundException} 404 and {@link DuplicateUserException} 409.</p>
 */
@Service
public class AdminUserServiceImpl implements AdminUserService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AdminUserServiceImpl.class);

    private static final String EMAIL_REGEX =
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    private static final String MOBILE_REGEX = "^[0-9]{10}$";

    private static final String USERNAME_REGEX = "^[A-Za-z0-9_ ]{3,50}$";

    private static final int MIN_PASSWORD_LENGTH = 8;

    private static final int MAX_PASSWORD_LENGTH = 20;

    private final UserRepo userRepo;

    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor injection: dependencies are final and the class can be
     * created in a unit test without Spring.
     *
     * @param userRepo        user repository
     * @param passwordEncoder BCrypt encoder for new passwords
     */
    public AdminUserServiceImpl(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<UserResponse> getAllUsers() {
        return userRepo.findAll()
                .stream()
                .map(this::toUserResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public UserResponse createAdmin(RegisterRequest request) {

        validate(request);

        // Lowercase so "A@x.com" and "a@x.com" cannot both register.
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String username = request.getUsername().trim();

        if (userRepo.existsByEmail(email)) {
            throw new DuplicateUserException(
                    "A user with this email already exists. Use Promote instead.");
        }

        if (userRepo.existsByUsername(username)) {
            throw new DuplicateUserException("Username already exists.");
        }

        User admin = new User();
        admin.setEmail(email);
        admin.setUsername(username);
        admin.setMobileNumber(request.getMobileNumber().trim());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        // The role is set by the server, never taken from the client.
        admin.setUserRole(UserRole.ADMIN);

        User saved = userRepo.save(admin);

        LOGGER.info("Admin created userId={}", saved.getUserId());

        return toUserResponse(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public UserResponse promoteToAdmin(Long userId) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));

        if (user.getUserRole() == UserRole.ADMIN) {
            throw new DuplicateUserException("This user is already an admin.");
        }

        user.setUserRole(UserRole.ADMIN);

        User saved = userRepo.save(user);

        LOGGER.info("User promoted to admin userId={}", saved.getUserId());

        return toUserResponse(saved);
    }

    /**
     * Checks every field and throws with a clear message on the first problem.
     */
    private void validate(RegisterRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request body is required.");
        }

        if (isBlank(request.getUsername())) {
            throw new IllegalArgumentException("Username is required.");
        }

        if (!request.getUsername().trim().matches(USERNAME_REGEX)) {
            throw new IllegalArgumentException("Username must be 3 to 50 characters.");
        }

        if (isBlank(request.getEmail())) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (!request.getEmail().trim().matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Email format is invalid.");
        }

        if (isBlank(request.getMobileNumber())) {
            throw new IllegalArgumentException("Mobile number is required.");
        }

        if (!request.getMobileNumber().trim().matches(MOBILE_REGEX)) {
            throw new IllegalArgumentException("Mobile number must be exactly 10 digits.");
        }

        if (isBlank(request.getPassword())) {
            throw new IllegalArgumentException("Password is required.");
        }

        int passwordLength = request.getPassword().length();

        if (passwordLength < MIN_PASSWORD_LENGTH || passwordLength > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be between 8 and 20 characters.");
        }
    }

    /**
     * @param value text to check
     * @return true when the text is null, empty or only spaces
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Converts an entity to the safe DTO (never includes the password).
     */
    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getUserRole() == null ? null : user.getUserRole().name(),
                user.getMobileNumber());
    }
}
