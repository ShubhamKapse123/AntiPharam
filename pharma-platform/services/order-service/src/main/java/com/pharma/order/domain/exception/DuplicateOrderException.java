package com.pharma.order.domain.exception;

import com.pharma.exception.DuplicateResourceException;

public class DuplicateOrderException extends DuplicateResourceException {
    public DuplicateOrderException(String message) {
        super(message);
    }
}
