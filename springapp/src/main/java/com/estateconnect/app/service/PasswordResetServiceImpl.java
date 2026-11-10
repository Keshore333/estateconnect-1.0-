package com.estateconnect.app.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estateconnect.app.exceptions.InvalidPasswordResetTokenException;
import com.estateconnect.app.model.AuthenticationProvider;
import com.estateconnect.app.model.PasswordResetToken;
import com.estateconnect.app.model.User;
import com.estateconnect.app.repository.PasswordResetTokenRepo;
import com.estateconnect.app.repository.UserRepo;

/**
 * Default implementation of {@link PasswordResetService}.
 *
 * <p><b>Security design.</b> The token is 32 random bytes from
 * {@link SecureRandom}, so it cannot be guessed. Only its SHA-256 hash is
 * stored, so someone who reads the database still cannot use a link. A link
 * works once and for 15 minutes; asking for a new link, or resetting the
 * password, cancels every older unused link. The link is delivered by a
 * {@link ResetLinkSender} (email, or the server log in demo mode).</p>
 */
@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    // 32 random bytes = 256 bits. Impossible to guess.
    private static final int TOKEN_BYTE_LENGTH = 32;

    // A reset link is valid for 15 minutes.
    private static final long TOKEN_EXPIRATION_MINUTES = 15L;

    // Generic message so the endpoint never tells anyone whether
    // an email is registered.
    private static final String INVALID_LINK_MESSAGE =
            "This reset link is invalid or has expired. "
                    + "Please request a new one.";

    private final UserRepo userRepo;
    private final PasswordResetTokenRepo tokenRepo;
    private final PasswordEncoder passwordEncoder;
    private final ResetLinkSender resetLinkSender;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * @param userRepo        repository for user accounts
     * @param tokenRepo       repository for reset tokens
     * @param passwordEncoder BCrypt encoder for the new password
     * @param resetLinkSender delivers the reset link to the user
     */
    public PasswordResetServiceImpl(
            UserRepo userRepo,
            PasswordResetTokenRepo tokenRepo,
            PasswordEncoder passwordEncoder,
            ResetLinkSender resetLinkSender) {

        this.userRepo = userRepo;
        this.tokenRepo = tokenRepo;
        this.passwordEncoder = passwordEncoder;
        this.resetLinkSender = resetLinkSender;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void requestReset(String email) {

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        Optional<User> found =
                userRepo.findByEmail(normalizedEmail);

        /*
         * Unknown email: do nothing, but DO NOT throw an error.
         * The controller returns the same message either way, so an
         * attacker cannot use this page to find registered emails.
         */
        if (found.isEmpty()) {
            LOGGER.info("Password reset requested for an unknown email");
            return;
        }

        User user = found.get();

        /*
         * Google accounts have no local password to reset.
         * They must sign in with Google.
         */
        if (user.getAuthenticationProvider() == AuthenticationProvider.GOOGLE
                || user.getPassword() == null) {

            LOGGER.info(
                    "Password reset skipped for Google account userId={}",
                    user.getUserId());
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // Only the newest link should work: kill older unused ones.
        invalidateUnusedTokens(user, now);

        String rawToken = generateToken();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setTokenHash(hash(rawToken));      // store the hash only
        resetToken.setUser(user);
        resetToken.setCreatedAt(now);
        resetToken.setExpiresAt(now.plusMinutes(TOKEN_EXPIRATION_MINUTES));

        tokenRepo.save(resetToken);

        // The raw token leaves the server only through the sender.
        resetLinkSender.sendResetLink(
                user,
                "/reset-password?token=" + rawToken);

        LOGGER.info(
                "Password reset token created userId={}",
                user.getUserId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {

        PasswordResetToken resetToken =
                tokenRepo.findWithUserByTokenHash(hash(rawToken.trim()))
                        .orElseThrow(() ->
                                new InvalidPasswordResetTokenException(
                                        INVALID_LINK_MESSAGE));

        LocalDateTime now = LocalDateTime.now();

        if (resetToken.isUsed() || resetToken.isExpired(now)) {
            throw new InvalidPasswordResetTokenException(
                    INVALID_LINK_MESSAGE);
        }

        User user = resetToken.getUser();

        // Same as registration: never store the plain password.
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);

        // This link is now spent, and so is any other open link.
        resetToken.setUsedAt(now);
        tokenRepo.save(resetToken);
        invalidateUnusedTokens(user, now);

        LOGGER.info(
                "Password reset completed userId={}",
                user.getUserId());
    }

    /**
     * Creates a new random token, URL-safe so it fits in {@code ?token=...}.
     *
     * @return the raw token (sent to the user, never stored)
     */
    private String generateToken() {

        byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(randomBytes);

        // URL-safe, so it can sit in ?token=... without escaping.
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    /**
     * Marks every still-unused token of this user as used, so only the newest
     * link works (on a new request) and no old link works after a reset.
     *
     * @param user the account owner
     * @param now  the time to record as "used"
     */
    private void invalidateUnusedTokens(User user, LocalDateTime now) {
        List<PasswordResetToken> openTokens = tokenRepo.findByUserAndUsedAtIsNull(user);
        openTokens.forEach(token -> token.setUsedAt(now));
        tokenRepo.saveAll(openTokens);
    }

    /**
     * SHA-256 hash of a token, as hex; this is what the database stores.
     *
     * @param rawToken the token from the link
     * @return the 64-character hex hash
     */
    private String hash(String rawToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes =
                    digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashBytes);   // Java 17

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable", exception);
        }
    }
}
