package com.pharma.order.domain.model;

public enum SagaStepStatus {
    PENDING,
    STARTED,
    COMPLETED,
    FAILED,
    COMPENSATING,
    COMPENSATED
}
