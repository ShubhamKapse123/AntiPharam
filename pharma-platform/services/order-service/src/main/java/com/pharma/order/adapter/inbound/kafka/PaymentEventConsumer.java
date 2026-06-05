package com.pharma.order.adapter.inbound.kafka;

import com.pharma.events.PaymentCompletedEvent;
import com.pharma.events.PaymentFailedEvent;
import com.pharma.order.application.saga.OrderSagaOrchestrator;
import com.pharma.order.domain.model.ProcessedEvent;
import com.pharma.order.infrastructure.persistence.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final OrderSagaOrchestrator sagaOrchestrator;
    private final ProcessedEventRepository processedEventRepository;

    @KafkaListener(topics = "pharma.payment.completed", groupId = "order-service-group")
    @Transactional
    public void consumePaymentCompleted(PaymentCompletedEvent event, Acknowledgment acknowledgment) {
        log.info("Received PaymentCompletedEvent: {} for orderId={}", event.getEventId(), event.getOrderId());

        if (processedEventRepository.existsById(event.getEventId())) {
            log.info("Event {} already processed. Skipping.", event.getEventId());
            acknowledgment.acknowledge();
            return;
        }

        try {
            Long orderId = Long.valueOf(event.getOrderId());
            sagaOrchestrator.onPaymentCompleted(orderId, event);

            processedEventRepository.save(ProcessedEvent.builder()
                    .eventId(event.getEventId())
                    .processedAt(LocalDateTime.now())
                    .build());

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process PaymentCompletedEvent {}", event.getEventId(), e);
            throw new RuntimeException("Failed to process event", e);
        }
    }

    @KafkaListener(topics = "pharma.payment.failed", groupId = "order-service-group")
    @Transactional
    public void consumePaymentFailed(PaymentFailedEvent event, Acknowledgment acknowledgment) {
        log.info("Received PaymentFailedEvent: {} for orderId={}", event.getEventId(), event.getOrderId());

        if (processedEventRepository.existsById(event.getEventId())) {
            log.info("Event {} already processed. Skipping.", event.getEventId());
            acknowledgment.acknowledge();
            return;
        }

        try {
            Long orderId = Long.valueOf(event.getOrderId());
            sagaOrchestrator.onPaymentFailed(orderId, event);

            processedEventRepository.save(ProcessedEvent.builder()
                    .eventId(event.getEventId())
                    .processedAt(LocalDateTime.now())
                    .build());

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process PaymentFailedEvent {}", event.getEventId(), e);
            throw new RuntimeException("Failed to process event", e);
        }
    }
}
