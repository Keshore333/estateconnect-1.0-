package com.estateconnect.app.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;

/**
 * Creates and verifies the JSON Web Tokens (JWT) used to authenticate
 * API requests after login.
 *
 * <p>A token stores the user's email (as the subject) and role, and is
 * signed with HMAC-SHA512 using a secret key. Anyone can read a JWT, but
 * only the server, which knows the secret, can create one with a valid
 * signature. A changed or forged token therefore fails verification.</p>
 *
 * <p>The secret is NOT hardcoded. It is read from the {@code jwt.secret}
 * property, which in {@code application.properties} comes from the
 * {@code JWT_SECRET} environment variable (with a development fallback).</p>
 */
@Component
public class JwtUtils {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(JwtUtils.class);

    /** How long a token stays valid after login. */
    private static final Duration TOKEN_VALIDITY = Duration.ofHours(24);

    /** Claim name under which the user's role is stored in the token. */
    public static final String ROLE_CLAIM = "role";

    /**
     * Minimum secret length. HS512 works best with a key of at least
     * 64 bytes; a short secret is easier to brute-force.
     */
    private static final int MIN_SECRET_LENGTH = 64;

    private final byte[] signingKey;

    /**
     * Creates the utility with the signing secret from configuration.
     *
     * @param secret value of the {@code jwt.secret} property
     * @throws IllegalStateException if the secret is missing or too short,
     *         so the application fails at startup instead of issuing weak tokens
     */
    public JwtUtils(@Value("${jwt.secret}") String secret) {

        if (secret == null || secret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(
                    "jwt.secret must be at least " + MIN_SECRET_LENGTH
                            + " characters. Set the JWT_SECRET environment variable.");
        }

        this.signingKey = secret.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Generates a signed token for a user who has just logged in.
     *
     * @param email the user's email, stored as the token subject
     * @param role  the user's role, e.g. {@code ADMIN} or {@code USER}
     * @return the compact, signed JWT string
     */
    public String generateToken(String email, String role) {

        Date issuedAt = new Date();
        Date expiresAt = new Date(issuedAt.getTime() + TOKEN_VALIDITY.toMillis());

        return Jwts.builder()
                .setSubject(email)
                .claim(ROLE_CLAIM, role)
                .setIssuedAt(issuedAt)
                .setExpiration(expiresAt)
                .signWith(SignatureAlgorithm.HS512, signingKey)
                .compact();
    }

    /**
     * Verifies the token's signature and expiry and returns its contents.
     *
     * @param token the JWT from the Authorization header
     * @return the verified claims (subject, role, dates)
     * @throws JwtException if the token is expired, tampered with or malformed
     * @throws IllegalArgumentException if the token is null or blank
     */
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .setSigningKey(signingKey)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Reads the user's email (the token subject).
     *
     * @param token a JWT
     * @return the email stored in the token
     */
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Reads the user's role.
     *
     * @param token a JWT
     * @return the role stored in the token
     */
    public String extractRole(String token) {
        return parseClaims(token).get(ROLE_CLAIM, String.class);
    }

    /**
     * Checks whether a token is genuine and still valid.
     *
     * <p>Each failure type is caught separately (instead of a generic
     * {@code Exception}) so the log says exactly why a token was rejected,
     * and unexpected programming errors are not silently swallowed.</p>
     *
     * @param token a JWT
     * @return {@code true} if the signature is correct and the token has not expired
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;

        } catch (ExpiredJwtException exception) {
            LOGGER.debug("JWT rejected: token has expired");

        } catch (SignatureException exception) {
            LOGGER.warn("JWT rejected: invalid signature");

        } catch (MalformedJwtException exception) {
            LOGGER.warn("JWT rejected: malformed token");

        } catch (UnsupportedJwtException exception) {
            LOGGER.warn("JWT rejected: unsupported token type");

        } catch (IllegalArgumentException exception) {
            LOGGER.debug("JWT rejected: token is empty");

        } catch (JwtException exception) {
            // Any other JWT-specific problem (e.g. token not valid yet).
            LOGGER.warn("JWT rejected: {}", exception.getClass().getSimpleName());
        }

        return false;
    }
}
