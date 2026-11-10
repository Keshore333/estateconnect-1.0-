package com.estateconnect.app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.estateconnect.app.model.User;

/**
 * Sends the password reset link to the user's email inbox (Gmail SMTP).
 *
 * @Primary: when the code asks for a ResetLinkSender, Spring picks
 * this one instead of LoggingResetLinkSender.
 *
 * Credentials come from environment variables (MAIL_USERNAME,
 * MAIL_PASSWORD, FRONTEND_BASE_URL), never from the committed
 * application.properties.
 *
 * If they are not set (for example on a teammate's IDE), it falls
 * back to the demo log sender so the app still works.
 */
@Service
@Primary
public class EmailResetLinkSender implements ResetLinkSender {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(EmailResetLinkSender.class);

    private final JavaMailSender mailSender;
    private final LoggingResetLinkSender fallbackSender;
    private final String mailUsername;
    private final String mailPassword;
    private final String frontendBaseUrl;

    /**
     * @param mailSender      Spring's mail client, configured from spring.mail.*
     * @param fallbackSender  log sender used when email is not configured
     * @param mailUsername    Gmail address that sends the email (MAIL_USERNAME)
     * @param mailPassword    Gmail App Password (MAIL_PASSWORD)
     * @param frontendBaseUrl address of the Angular app, put in front of the link (FRONTEND_BASE_URL)
     */
    public EmailResetLinkSender(
            JavaMailSender mailSender,
            LoggingResetLinkSender fallbackSender,
            @Value("${spring.mail.username:}") String mailUsername,
            @Value("${spring.mail.password:}") String mailPassword,
            @Value("${app.frontend.base-url:}") String frontendBaseUrl) {

        this.mailSender = mailSender;
        this.fallbackSender = fallbackSender;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    /**
     * Emails the reset link, or logs it when email is not configured.
     *
     * <p>A sending error is logged but not reported to the website user, so the
     * "forgot password" page looks the same whether or not the email exists.</p>
     *
     * @param user      the account owner
     * @param resetPath path and token of the reset page
     */
    @Override
    public void sendResetLink(User user, String resetPath) {

        if (!isConfigured()) {
            LOGGER.warn(
                    "Email is not configured (MAIL_USERNAME, MAIL_PASSWORD, "
                            + "FRONTEND_BASE_URL); using demo log sender");
            fallbackSender.sendResetLink(user, resetPath);
            return;
        }

        // e.g. https://my-frontend/proxy/8081 + /reset-password?token=...
        String resetLink = stripTrailingSlash(frontendBaseUrl) + resetPath;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailUsername);
        message.setTo(user.getEmail());
        message.setSubject("Property Nexus - Reset your password");
        message.setText(
                "Hi " + user.getUsername() + ",\n\n"
                        + "We received a request to reset your Property Nexus password.\n"
                        + "Open this link to choose a new password:\n\n"
                        + resetLink + "\n\n"
                        + "The link is valid for 15 minutes and can be used only once.\n"
                        + "If you did not request this, ignore this email; "
                        + "your password will not change.\n\n"
                        + "- Property Nexus");

        try {
            mailSender.send(message);

            LOGGER.info(
                    "Password reset email sent userId={}",
                    user.getUserId());

        } catch (MailException exception) {
            /*
             * Do NOT tell the website user that sending failed:
             * the response must look the same for every email.
             * Log the reason (without the token) for the developer.
             */
            LOGGER.error(
                    "Password reset email could not be sent userId={} reason={}",
                    user.getUserId(),
                    exception.getMessage());
        }
    }

    /**
     * @return true when the sender address, App Password and frontend address are all set
     */
    private boolean isConfigured() {
        return !mailUsername.isBlank()
                && !mailPassword.isBlank()
                && !frontendBaseUrl.isBlank();
    }

    /**
     * Removes one trailing "/", so joining the path does not produce "//".
     *
     * @param url the frontend address
     * @return the address without a trailing slash
     */
    private String stripTrailingSlash(String url) {
        return url.endsWith("/")
                ? url.substring(0, url.length() - 1)
                : url;
    }
}
