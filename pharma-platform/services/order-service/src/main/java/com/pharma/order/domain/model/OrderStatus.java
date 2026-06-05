package com.pharma.order.domain.model;

public enum OrderStatus {
    PENDING,
    INVENTORY_RESERVED,
    PAYMENT_PROCESSING,
    PAYMENT_COMPLETED,
    APPROVED,
    FULFILLED,
    CANCELLED,
    FAILED,
    COMPENSATING,
    COMPENSATION_FAILED
}
