package com.pharma.order.adapter.inbound.kafka;

import com.pharma.events.InventoryReservedEvent;
import com.pharma.events.InventoryReservationFailedEvent;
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
public class InventoryEventConsumer {

    private final OrderSagaOrchestrator sagaOrchestrator;
    private final ProcessedEventRepository processedEventRepository;

    @KafkaListener(topics = "pharma.inventory.reserved", groupId = "order-service-group")
    @Transactional
    public void consumeInventoryReserved(InventoryReservedEvent event, Acknowledgment acknowledgment) {
        log.info("Received InventoryReservedEvent: {}", event.getEventId());
        
        if (processedEventRepository.existsById(event.getEventId())) {
            log.info("Event {} already processed. Skipping.", event.getEventId());
            acknowledgment.acknowledge();
            return;
        }

        try {
            Long orderId = Long.valueOf(event.getOrderId());
            sagaOrchestrator.onInventoryReserved(orderId, event);

            processedEventRepository.save(ProcessedEvent.builder()
                    .eventId(event.getEventId())
                    .processedAt(LocalDateTime.now())
                    .build());

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process InventoryReservedEvent {}", event.getEventId(), e);
            throw new RuntimeException("Failed to process event", e); // triggers retry and DLT
        }
    }

    @KafkaListener(topics = "pharma.inventory.reservation.failed", groupId = "order-service-group")
    @Transactional
    public void consumeInventoryReservationFailed(InventoryReservationFailedEvent event, Acknowledgment acknowledgment) {
        log.info("Received InventoryReservationFailedEvent: {} for orderId={}", event.getEventId(), event.getOrderId());

        if (processedEventRepository.existsById(event.getEventId())) {
            log.info("Event {} already processed. Skipping.", event.getEventId());
            acknowledgment.acknowledge();
            return;
        }

        try {
            Long orderId = Long.valueOf(event.getOrderId());
            sagaOrchestrator.onInventoryReservationFailed(orderId, event.getReason());

            processedEventRepository.save(ProcessedEvent.builder()
                    .eventId(event.getEventId())
                    .processedAt(LocalDateTime.now())
                    .build());

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process InventoryReservationFailedEvent {}", event.getEventId(), e);
            throw new RuntimeException("Failed to process event", e);
        }
    }
}

