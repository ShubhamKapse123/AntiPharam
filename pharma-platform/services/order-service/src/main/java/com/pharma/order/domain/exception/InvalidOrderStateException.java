package com.pharma.order.domain.exception;

import com.pharma.exception.ValidationException;

public class InvalidOrderStateException extends ValidationException {
    public InvalidOrderStateException(String message) {
        super(message);
    }
}
