package com.estateconnect.app.config;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Authenticates API requests that carry a JWT.
 *
 * <p>Runs once for every HTTP request, before Spring Security checks
 * access rules. If the request has an {@code Authorization: Bearer <token>}
 * header with a valid token, this filter puts the user (email + role) into
 * the {@link SecurityContextHolder}. {@code SecurityConfig} then decides
 * whether that user may call the endpoint (for example, only
 * {@code ROLE_ADMIN} may call {@code /api/admin/**}).</p>
 *
 * <p>If the header is missing, empty or the token is invalid, the request
 * continues WITHOUT an authenticated user. Protected endpoints then answer
 * 401 through {@link JwtAuthenticationEntryPoint}; public endpoints such as
 * login keep working.</p>
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    /** HTTP header that carries the token. */
    private static final String AUTHORIZATION_HEADER = "Authorization";

    /** Prefix before the token inside the header value. */
    private static final String BEARER_PREFIX = "Bearer ";

    /** Spring Security expects role authorities to start with this prefix. */
    private static final String ROLE_PREFIX = "ROLE_";

    private final JwtUtils jwtUtils;

    /**
     * @param jwtUtils utility used to verify tokens and read their claims
     */
    public JwtAuthenticationFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    /**
     * Reads the Bearer token (if any), verifies it, and sets the
     * authenticated user for this request.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        // No token: continue as an anonymous request.
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();

        // "Bearer " followed by nothing: no point trying to parse it.
        if (token.isEmpty()) {
            LOGGER.debug("Authorization header has an empty Bearer token");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Parse once: verifies the signature and expiry and returns the claims.
            Claims claims = jwtUtils.parseClaims(token);

            String email = claims.getSubject();
            String role = claims.get(JwtUtils.ROLE_CLAIM, String.class);

            if (email == null || email.isBlank()) {
                throw new IllegalArgumentException("JWT email is missing");
            }

            if (role == null || role.isBlank()) {
                throw new IllegalArgumentException("JWT role is missing");
            }

            SimpleGrantedAuthority authority =
                    new SimpleGrantedAuthority(ROLE_PREFIX + normalizeRole(role));

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            Collections.singletonList(authority));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            LOGGER.debug(
                    "JWT authentication established email={} authorities={}",
                    email,
                    authentication.getAuthorities());

        } catch (ExpiredJwtException exception) {
            rejectToken(request, "token has expired");

        } catch (SignatureException exception) {
            rejectToken(request, "invalid signature");

        } catch (MalformedJwtException exception) {
            rejectToken(request, "malformed token");

        } catch (UnsupportedJwtException exception) {
            rejectToken(request, "unsupported token");

        } catch (IllegalArgumentException exception) {
            rejectToken(request, exception.getMessage());

        } catch (JwtException exception) {
            rejectToken(request, exception.getClass().getSimpleName());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Turns "admin", "ADMIN" or "ROLE_ADMIN" into "ADMIN".
     */
    private String normalizeRole(String role) {

        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);

        if (normalizedRole.startsWith(ROLE_PREFIX)) {
            normalizedRole = normalizedRole.substring(ROLE_PREFIX.length());
        }

        return normalizedRole;
    }

    /**
     * Clears any partial authentication and logs why the token was refused.
     * The token itself is never logged.
     */
    private void rejectToken(HttpServletRequest request, String reason) {

        SecurityContextHolder.clearContext();

        LOGGER.warn(
                "JWT authentication failed for {} {}: {}",
                request.getMethod(),
                request.getRequestURI(),
                reason);
    }
}
