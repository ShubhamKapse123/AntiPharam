package com.pharma.order.adapter.inbound.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharma.events.InventoryReservedEvent;
import com.pharma.order.domain.model.OrderStatus;
import com.pharma.order.domain.model.ProcessedEvent;
import com.pharma.order.infrastructure.persistence.OrderRepository;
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

    private final OrderRepository orderRepository;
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
            orderRepository.findById(orderId).ifPresent(order -> {
                order.setStatus(OrderStatus.APPROVED);
                orderRepository.save(order);
                log.info("Order {} approved based on inventory reservation.", orderId);
            });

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
}
