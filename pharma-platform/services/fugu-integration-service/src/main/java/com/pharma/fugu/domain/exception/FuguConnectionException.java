package com.pharma.fugu.domain.exception;

import com.pharma.exception.ExternalSystemException;

public class FuguConnectionException extends ExternalSystemException {
    public FuguConnectionException(String message) {
        super(message);
    }

    public FuguConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
