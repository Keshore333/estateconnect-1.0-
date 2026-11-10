package com.estateconnect.app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.estateconnect.app.model.User;

/**
 * DEMO MODE ONLY.
 *
 * Writes the reset link to the backend log instead of emailing it.
 * The link is NOT returned in the HTTP response, so a person using
 * the website cannot see it; only someone with access to the server
 * (the developer / evaluator) can. The log plays the role of the
 * user's inbox.
 *
 * Used as the fallback of {@link EmailResetLinkSender} when the mail
 * settings are missing (for example on a teammate's IDE). In a real
 * deployment tokens must never be logged.
 */
@Service
public class LoggingResetLinkSender implements ResetLinkSender {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(LoggingResetLinkSender.class);

    /**
     * Writes the reset link to the server log (WARN level).
     *
     * @param user      the account owner
     * @param resetPath path and token of the reset page
     */
    @Override
    public void sendResetLink(User user, String resetPath) {

        LOGGER.warn(
                "[DEMO] Password reset link for userId={} email={} -> "
                        + "open <your-frontend-url>{}",
                user.getUserId(),
                user.getEmail(),
                resetPath);
    }
}
