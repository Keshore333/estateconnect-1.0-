package com.estateconnect.app.service;

/**
 * "Forgot password" flow: email a one-time link, then set a new password with it.
 */
public interface PasswordResetService {

    /**
     * Starts a reset: creates a one-time token and sends the reset link.
     * Never reveals whether the email exists; an unknown email or a Google
     * account simply gets nothing.
     *
     * @param email the email typed on the "forgot password" page
     */
    void requestReset(String email);

    /**
     * Finishes a reset using the token from the link.
     *
     * @param rawToken    the token from the link
     * @param newPassword the new password (already validated)
     * @throws com.estateconnect.app.exceptions.InvalidPasswordResetTokenException
     *         if the token is unknown, already used or expired
     */
    void resetPassword(String rawToken, String newPassword);
}
