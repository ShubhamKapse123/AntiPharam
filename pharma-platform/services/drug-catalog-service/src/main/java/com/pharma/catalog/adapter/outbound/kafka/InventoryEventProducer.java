package com.pharma.catalog.adapter.outbound.kafka;

import com.pharma.events.InventoryReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC_RESERVED = "pharma.inventory.reserved";
    private static final String TOPIC_RELEASED = "pharma.inventory.released";

    public void publishInventoryReservedEvent(InventoryReservedEvent event) {
        log.info("Publishing InventoryReservedEvent: {} | correlationId: {}", event.getEventId(), MDC.get("correlationId"));
        kafkaTemplate.send(TOPIC_RESERVED, event.getDrugCode(), event);
    }

    public void publishInventoryReleasedEvent(String drugCode, Object payload) {
        log.info("Publishing InventoryReleasedEvent: {} | correlationId: {}", drugCode, MDC.get("correlationId"));
        kafkaTemplate.send(TOPIC_RELEASED, drugCode, payload);
    }
}
