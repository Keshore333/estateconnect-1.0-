package com.estateconnect.app.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estateconnect.app.exceptions.InvalidOAuthLoginCodeException;
import com.estateconnect.app.model.OAuthLoginCode;
import com.estateconnect.app.model.User;
import com.estateconnect.app.repository.OAuthLoginCodeRepo;

/**
 * Default implementation of {@link OAuthLoginCodeService}.
 *
 * <p>A code is 32 random bytes, valid for 60 seconds and usable once. Only
 * its SHA-256 hash is stored, so a copy of the database cannot be used to sign
 * in.</p>
 */
@Service
public class OAuthLoginCodeServiceImpl
        implements OAuthLoginCodeService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    OAuthLoginCodeServiceImpl.class);

    private static final int CODE_BYTE_LENGTH = 32;

    private static final long CODE_EXPIRATION_SECONDS =
            60L;

    private static final char[] HEX_CHARACTERS =
            "0123456789abcdef".toCharArray();

    private final OAuthLoginCodeRepo loginCodeRepo;
    private final SecureRandom secureRandom;

    /**
     * @param loginCodeRepo repository for login codes
     */
    public OAuthLoginCodeServiceImpl(
            OAuthLoginCodeRepo loginCodeRepo) {

        this.loginCodeRepo = loginCodeRepo;
        this.secureRandom = new SecureRandom();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public String createLoginCode(User user) {

        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException(
                    "A persisted user is required");
        }

        String rawCode = generateCode();

        LocalDateTime currentTime =
                LocalDateTime.now();

        OAuthLoginCode loginCode =
                new OAuthLoginCode();

        loginCode.setCodeHash(
                hashCode(rawCode));

        loginCode.setUser(user);
        loginCode.setCreatedAt(currentTime);

        loginCode.setExpiresAt(
                currentTime.plusSeconds(
                        CODE_EXPIRATION_SECONDS));

        loginCodeRepo.save(loginCode);

        LOGGER.info(
                "OAuth login code created userId={}",
                user.getUserId());

        return rawCode;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public User consumeLoginCode(String rawCode) {

        if (rawCode == null
                || rawCode.trim().isEmpty()) {

            throw new InvalidOAuthLoginCodeException(
                    "OAuth login code is required");
        }

        String codeHash =
                hashCode(rawCode);

        OAuthLoginCode loginCode =
                loginCodeRepo
                        .findWithUserByCodeHash(
                                codeHash)
                        .orElseThrow(() ->
                                new InvalidOAuthLoginCodeException(
                                        "OAuth login code is invalid"));

        LocalDateTime currentTime =
                LocalDateTime.now();

        if (loginCode.isUsed()) {
            throw new InvalidOAuthLoginCodeException(
                    "OAuth login code has already been used");
        }

        if (loginCode.isExpired(currentTime)) {
            throw new InvalidOAuthLoginCodeException(
                    "OAuth login code has expired");
        }

        loginCode.setUsedAt(currentTime);

        loginCodeRepo.save(loginCode);

        LOGGER.info(
                "OAuth login code consumed successfully userId={}",
                loginCode.getUser().getUserId());

        return loginCode.getUser();
    }

    /**
     * Creates a random URL-safe code.
     *
     * @return the raw code
     */
    private String generateCode() {

        byte[] randomBytes =
                new byte[CODE_BYTE_LENGTH];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    /**
     * SHA-256 hash of a code, as hex; this is what the database stores.
     *
     * @param rawCode the raw code
     * @return the 64-character hex hash
     */
    private String hashCode(String rawCode) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance(
                            "SHA-256");

            byte[] hashBytes =
                    digest.digest(
                            rawCode.getBytes(
                                    StandardCharsets.UTF_8));

            return convertToHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable",
                    exception);
        }
    }

    /**
     * Converts bytes to lower-case hex text, two characters per byte.
     *
     * @param bytes the bytes to convert
     * @return the hex text
     */
    private String convertToHex(byte[] bytes) {

        char[] result =
                new char[bytes.length * 2];

        for (int index = 0;
                index < bytes.length;
                index++) {

            int value = bytes[index] & 0xFF;

            result[index * 2] =
                    HEX_CHARACTERS[value >>> 4];

            result[index * 2 + 1] =
                    HEX_CHARACTERS[value & 0x0F];
        }

        return new String(result);
    }
}