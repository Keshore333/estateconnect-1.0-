package com.estateconnect.app.config;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Sends the response when an unauthenticated request reaches a protected
 * endpoint (no token, or an invalid or expired token).
 *
 * <p>Answers with HTTP 401 and a short, generic JSON body. The internal
 * {@link AuthenticationException} message is written to the server log
 * only and never sent to the client, because it can reveal how
 * authentication works internally.</p>
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);

    private static final String CLIENT_MESSAGE =
            "Authentication is required to access this resource.";

    private final ObjectMapper objectMapper;

    /**
     * @param objectMapper Spring's JSON mapper, used to write the error body
     */
    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Writes a generic 401 Unauthorized JSON response.
     *
     * @param request       the request that was rejected
     * @param response      the response to write to
     * @param authException the reason (logged, not returned)
     */
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        // Details stay on the server.
        LOGGER.debug(
                "Unauthenticated request to {} {}: {}",
                request.getMethod(),
                request.getRequestURI(),
                authException.getMessage());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        body.put("error", "Unauthorized");
        body.put("message", CLIENT_MESSAGE);
        body.put("path", request.getRequestURI());

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
