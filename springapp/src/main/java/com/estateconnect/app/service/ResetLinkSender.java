package com.estateconnect.app.service;

import com.estateconnect.app.model.User;

/**
 * Delivers a password reset link to the account owner.
 *
 * <p>The whole security of "forgot password" depends on this: the link must
 * reach ONLY the real owner (normally their inbox).</p>
 *
 * <p>Implementations: {@link EmailResetLinkSender} (used by default, it is
 * {@code @Primary}) sends an email; {@link LoggingResetLinkSender} writes the
 * link to the server log and is used when email is not configured. The reset
 * service depends only on this interface, so the delivery method can change
 * without touching it.</p>
 */
public interface ResetLinkSender {

    /**
     * Sends the reset link to the user.
     *
     * @param user      the account owner
     * @param resetPath path and token, e.g. {@code /reset-password?token=...};
     *                  the sender adds the frontend address in front
     */
    void sendResetLink(User user, String resetPath);
}
