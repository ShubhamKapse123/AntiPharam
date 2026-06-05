package com.pharma.order.infrastructure.persistence;

import com.pharma.order.domain.model.SagaStep;
import com.pharma.order.domain.model.SagaStepStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SagaStepRepository extends JpaRepository<SagaStep, Long> {
    List<SagaStep> findByOrderIdOrderByStepOrderAsc(Long orderId);
    Optional<SagaStep> findByOrderIdAndStepName(Long orderId, String stepName);
    List<SagaStep> findByOrderIdAndStatusOrderByStepOrderDesc(Long orderId, SagaStepStatus status);
}
