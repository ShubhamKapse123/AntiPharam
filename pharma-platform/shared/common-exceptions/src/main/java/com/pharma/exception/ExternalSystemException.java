package com.pharma.exception;

public class ExternalSystemException extends PharmaBaseException {
    public ExternalSystemException(String message) {
        super(message);
    }

    public ExternalSystemException(String message, Throwable cause) {
        super(message, cause);
    }
}
