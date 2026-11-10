package com.estateconnect.app.exceptions;

public class InvalidOAuthLoginCodeException
        extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidOAuthLoginCodeException(
            String message) {

        super(message);
    }
}