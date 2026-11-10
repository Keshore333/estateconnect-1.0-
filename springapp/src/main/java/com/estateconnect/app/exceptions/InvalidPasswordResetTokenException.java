package com.estateconnect.app.exceptions;

/*
 * Thrown when a reset link is unknown, expired or already used.
 *
 * It extends IllegalArgumentException on purpose: the existing
 * GlobalExceptionHandler already turns IllegalArgumentException
 * into a 400 Bad Request with this message, so no handler change
 * is needed.
 */
public class InvalidPasswordResetTokenException
        extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public InvalidPasswordResetTokenException(String message) {
        super(message);
    }
}
