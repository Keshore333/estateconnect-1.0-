package com.estateconnect.app.exceptions;

public class DuplicatePropertyException extends RuntimeException {
    public DuplicatePropertyException(String message) {
        super(message);
    }
}
