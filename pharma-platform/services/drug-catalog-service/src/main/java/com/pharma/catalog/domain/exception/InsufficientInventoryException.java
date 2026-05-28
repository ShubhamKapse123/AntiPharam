package com.pharma.catalog.domain.exception;

import com.pharma.exception.ValidationException;

public class InsufficientInventoryException extends ValidationException {
    public InsufficientInventoryException(String message) {
        super(message);
    }
}
