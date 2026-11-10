package com.estateconnect.app.config;

import java.io.IOException;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Runs when "Sign in with Google" fails, and sends the user back to the
 * Angular login page with a message: {@code /login?oauthError=<message>}.
 *
 * <p>The message tells the user the real reason only when it is one we wrote
 * ourselves in {@code CustomOidcUserService} (for example "An account already
 * exists with this email. Please sign in using email and password."), or when
 * the user cancelled on Google's page. Any other error gets a generic message,
 * so internal error details never reach the browser; the full reason is
 * always written to the server log.</p>
 */
@Component
public class OAuth2AuthenticationFailureHandler
        implements AuthenticationFailureHandler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(OAuth2AuthenticationFailureHandler.class);

    /** Query parameter the login page reads. */
    static final String ERROR_PARAM = "oauthError";

    static final String GENERIC_MESSAGE =
            "Google sign-in failed. Please try again.";
    static final String CANCELLED_MESSAGE =
            "Google sign-in was cancelled.";

    /** Error code Google returns when the user clicks "Cancel". */
    private static final String ACCESS_DENIED = "access_denied";

    /** Our own error codes, whose descriptions are safe to show to the user. */
    private static final Set<String> USER_FACING_CODES =
            Set.of("account_conflict", "invalid_google_account");

    private final String frontendLoginUrl;

    /**
     * @param frontendLoginUrl address of the Angular login page (app.frontend.login-url)
     */
    public OAuth2AuthenticationFailureHandler(
            @Value("${app.frontend.login-url}")
            String frontendLoginUrl) {

        this.frontendLoginUrl = frontendLoginUrl;
    }

    /**
     * Logs the failure and redirects to the login page with a message.
     *
     * @param request   the current request
     * @param response  used to send the redirect
     * @param exception why the sign-in failed
     * @throws IOException if the redirect cannot be sent
     */
    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException, ServletException {

        LOGGER.warn("Google sign-in failed: {}", exception.getMessage());

        String redirectUrl =
                UriComponentsBuilder
                        .fromUriString(frontendLoginUrl)
                        .queryParam(ERROR_PARAM, userMessage(exception))
                        .build()
                        .encode()
                        .toUriString();

        response.sendRedirect(redirectUrl);
    }

    /**
     * Chooses the message shown on the login page.
     *
     * @param exception why the sign-in failed
     * @return our own description, the "cancelled" message, or the generic message
     */
    static String userMessage(AuthenticationException exception) {
        if (exception instanceof OAuth2AuthenticationException oauthException) {
            OAuth2Error error = oauthException.getError();

            if (ACCESS_DENIED.equals(error.getErrorCode())) {
                return CANCELLED_MESSAGE;
            }
            if (USER_FACING_CODES.contains(error.getErrorCode())
                    && StringUtils.hasText(error.getDescription())) {
                return error.getDescription();
            }
        }
        return GENERIC_MESSAGE;
    }
}
