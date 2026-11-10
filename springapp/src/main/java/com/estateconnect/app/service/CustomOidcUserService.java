package com.estateconnect.app.service;

import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estateconnect.app.model.AuthenticationProvider;
import com.estateconnect.app.model.User;
import com.estateconnect.app.model.UserRole;
import com.estateconnect.app.repository.UserRepo;

/**
 * Runs after Google confirms who the user is, and links that Google
 * identity to an account in our database.
 *
 * <p>Spring Security calls {@link #loadUser(OidcUserRequest)} during
 * "Sign in with Google". The rules:</p>
 * <ul>
 *   <li>Known Google identity (same "sub" id): update the stored email.</li>
 *   <li>New Google identity, email belongs to a Google account: link it.</li>
 *   <li>New Google identity, email belongs to a password (LOCAL) account:
 *       refuse with {@code account_conflict}, so nobody can take over a
 *       password account just by owning the same Gmail address.</li>
 *   <li>Unknown email: create a new USER account with a unique username and
 *       no password.</li>
 * </ul>
 * <p>Google accounts whose email is not verified are refused.</p>
 */
@Service
public class CustomOidcUserService extends OidcUserService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    CustomOidcUserService.class);

    private static final String INVALID_GOOGLE_ACCOUNT =
            "invalid_google_account";

    private static final String ACCOUNT_CONFLICT =
            "account_conflict";

    private static final int MAX_USERNAME_LENGTH = 50;

    private final UserRepo userRepo;

    /**
     * @param userRepo repository for user accounts
     */
    public CustomOidcUserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    /**
     * Loads the Google user and creates or updates the matching account.
     *
     * @param userRequest the request Spring builds from Google's response
     * @return the Google user, unchanged
     * @throws OAuth2AuthenticationException if the identity is incomplete or
     *         conflicts with an existing account
     */
    @Override
    @Transactional
    public OidcUser loadUser(
            OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {

        LOGGER.info(
                "BEGIN Google OIDC user synchronization");

        OidcUser oidcUser =
                super.loadUser(userRequest);

        LOGGER.info(
                "Google identity loaded subjectPresent={} emailPresent={}",
                oidcUser.getSubject() != null,
                oidcUser.getEmail() != null);

        synchronizeGoogleUser(oidcUser);

        LOGGER.info(
                "SUCCESS Google OIDC user synchronization");

        return oidcUser;
    }

    /**
     * Finds the account for this Google identity, or creates one (rules in the class description).
     *
     * @param oidcUser the user returned by Google
     * @return the saved account
     */
    private User synchronizeGoogleUser(
            OidcUser oidcUser) {

        String subject =
                normalizeValue(
                        oidcUser.getSubject());

        String email =
                normalizeEmail(
                        oidcUser.getEmail());

        validateGoogleIdentity(
                oidcUser,
                subject,
                email);

        Optional<User> userBySubject =
                userRepo.findByIdentityProviderSubject(
                        subject);

        if (userBySubject.isPresent()) {
            return updateExistingGoogleUser(
                    userBySubject.get(),
                    email);
        }

        Optional<User> userByEmail =
                userRepo.findByEmail(email);

        if (userByEmail.isPresent()) {
            return handleExistingEmailAccount(
                    userByEmail.get(),
                    subject);
        }

        return createGoogleUser(
                oidcUser,
                subject,
                email);
    }

    /**
     * Refuses a Google identity without an id, without an email, or with an unverified email.
     *
     * @param oidcUser the user returned by Google
     * @param subject  Google's permanent id for the person, normalized
     * @param email    the email, normalized
     * @throws OAuth2AuthenticationException with {@code invalid_google_account}
     */
    private void validateGoogleIdentity(
            OidcUser oidcUser,
            String subject,
            String email) {

        if (subject == null) {
            throw createOAuthException(
                    INVALID_GOOGLE_ACCOUNT,
                    "Google account identifier is missing");
        }

        if (email == null) {
            throw createOAuthException(
                    INVALID_GOOGLE_ACCOUNT,
                    "Google account email is missing");
        }

        if (!Boolean.TRUE.equals(
                oidcUser.getEmailVerified())) {

            throw createOAuthException(
                    INVALID_GOOGLE_ACCOUNT,
                    "Google account email is not verified");
        }
    }

    /**
     * Links a new Google identity to an existing account with the same email,
     * but only if that account is a Google account.
     *
     * @param existingUser the account with the same email
     * @param subject      Google's id for the person
     * @return the updated account
     * @throws OAuth2AuthenticationException with {@code account_conflict} for a password account
     */
    private User handleExistingEmailAccount(
            User existingUser,
            String subject) {

        if (existingUser.getAuthenticationProvider()
                == AuthenticationProvider.LOCAL) {

            LOGGER.warn(
                    "Google login rejected because email "
                            + "belongs to a local account userId={}",
                    existingUser.getUserId());

            throw createOAuthException(
                    ACCOUNT_CONFLICT,
                    "An account already exists with this email. "
                            + "Please sign in using email and password.");
        }

        if (existingUser.getAuthenticationProvider()
                != AuthenticationProvider.GOOGLE) {

            throw createOAuthException(
                    ACCOUNT_CONFLICT,
                    "The account uses a different "
                            + "authentication provider");
        }

        existingUser.setIdentityProviderSubject(subject);

        User savedUser =
                userRepo.save(existingUser);

        LOGGER.info(
                "Google identity linked successfully userId={}",
                savedUser.getUserId());

        return savedUser;
    }

    /**
     * Creates a new USER account for a first Google sign-in (no password, no mobile number).
     *
     * @param oidcUser the user returned by Google
     * @param subject  Google's id for the person
     * @param email    the email
     * @return the saved account
     */
    private User createGoogleUser(
            OidcUser oidcUser,
            String subject,
            String email) {

        User user = new User();

        user.setIdentityProviderSubject(subject);
        user.setAuthenticationProvider(
                AuthenticationProvider.GOOGLE);

        user.setEmail(email);
        user.setUsername(
                generateUniqueUsername(
                        oidcUser,
                        email));

        user.setPassword(null);
        user.setMobileNumber(null);
        user.setUserRole(UserRole.USER);

        User savedUser =
                userRepo.save(user);

        LOGGER.info(
                "Google user created successfully "
                        + "userId={} role={}",
                savedUser.getUserId(),
                savedUser.getUserRole());

        return savedUser;
    }

    /**
     * Updates the stored email of a returning Google user (it may have changed on Google's side).
     *
     * @param user  the account linked to this Google id
     * @param email the current email from Google
     * @return the saved account
     * @throws OAuth2AuthenticationException if the linked account is not a Google account
     */
    private User updateExistingGoogleUser(
            User user,
            String email) {

        if (user.getAuthenticationProvider()
                != AuthenticationProvider.GOOGLE) {

            throw createOAuthException(
                    ACCOUNT_CONFLICT,
                    "The Google identity is linked "
                            + "to an invalid local account");
        }

        user.setEmail(email);

        User savedUser =
                userRepo.save(user);

        LOGGER.info(
                "Existing Google user synchronized userId={}",
                savedUser.getUserId());

        return savedUser;
    }

    /**
     * Builds a free username from Google's preferred username, else the full
     * name, else the part of the email before "@", else "google_user"; adds
     * _1, _2, ... while the name is taken, and keeps it within 50 characters.
     *
     * @param oidcUser the user returned by Google
     * @param email    the email
     * @return a username no other account uses
     */
    private String generateUniqueUsername(
            OidcUser oidcUser,
            String email) {

        String baseUsername =
                normalizeUsername(
                        oidcUser.getPreferredUsername());

        if (baseUsername == null) {
            baseUsername =
                    normalizeUsername(
                            oidcUser.getFullName());
        }

        if (baseUsername == null) {
            baseUsername =
                    normalizeUsername(
                            email.substring(
                                    0,
                                    email.indexOf('@')));
        }

        if (baseUsername == null
                || baseUsername.length() < 3) {

            baseUsername = "google_user";
        }

        baseUsername =
                limitUsernameLength(
                        baseUsername,
                        MAX_USERNAME_LENGTH - 6);

        String candidate = baseUsername;
        int suffix = 1;

        while (userRepo.existsByUsername(candidate)) {

            String suffixValue =
                    "_" + suffix;

            candidate =
                    limitUsernameLength(
                            baseUsername,
                            MAX_USERNAME_LENGTH
                                    - suffixValue.length())
                            + suffixValue;

            suffix++;
        }

        return candidate;
    }

    /**
     * Replaces characters the username rules do not allow with "_" and collapses spaces.
     *
     * @param username the raw name
     * @return the cleaned name, or null when it is empty
     */
    private String normalizeUsername(
            String username) {

        String normalizedValue =
                normalizeValue(username);

        if (normalizedValue == null) {
            return null;
        }

        normalizedValue =
                normalizedValue.replaceAll(
                        "[^A-Za-z0-9_ ]",
                        "_");

        normalizedValue =
                normalizedValue.replaceAll(
                        "\\s+",
                        " ");

        return normalizeValue(normalizedValue);
    }

    /**
     * @param username      the name
     * @param maximumLength the maximum number of characters
     * @return the name, cut to the maximum length
     */
    private String limitUsernameLength(
            String username,
            int maximumLength) {

        if (username.length() <= maximumLength) {
            return username;
        }

        return username.substring(
                0,
                maximumLength);
    }

    /**
     * @param email the raw email
     * @return the trimmed, lower-case email, or null when it is empty
     */
    private String normalizeEmail(String email) {

        String normalizedEmail =
                normalizeValue(email);

        if (normalizedEmail == null) {
            return null;
        }

        return normalizedEmail.toLowerCase(
                Locale.ROOT);
    }

    /**
     * @param value the raw text
     * @return the trimmed text, or null when it is null or empty
     */
    private String normalizeValue(String value) {

        if (value == null) {
            return null;
        }

        String normalizedValue = value.trim();

        if (normalizedValue.isEmpty()) {
            return null;
        }

        return normalizedValue;
    }

    /**
     * Builds the error that ends the Google sign-in. Spring then calls
     * {@code OAuth2AuthenticationFailureHandler}, which sends the user back to
     * the login page with a generic "Google authentication failed" message;
     * the detailed description stays in the server log.
     *
     * @param errorCode   {@code invalid_google_account} or {@code account_conflict}
     * @param description message for the log and the user
     * @return the exception to throw
     */
    private OAuth2AuthenticationException
            createOAuthException(
                    String errorCode,
                    String description) {

        OAuth2Error error =
                new OAuth2Error(
                        errorCode,
                        description,
                        null);

        return new OAuth2AuthenticationException(
                error,
                description);
    }
}