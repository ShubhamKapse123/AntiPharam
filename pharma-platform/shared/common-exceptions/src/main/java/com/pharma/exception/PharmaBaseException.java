package com.pharma.exception;

public abstract class PharmaBaseException extends RuntimeException {
    public PharmaBaseException(String message) {
        super(message);
    }

    public PharmaBaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
