package com.pharma.catalog.domain.exception;

import com.pharma.exception.ResourceNotFoundException;

public class DrugNotFoundException extends ResourceNotFoundException {
    public DrugNotFoundException(String message) {
        super(message);
    }
}
