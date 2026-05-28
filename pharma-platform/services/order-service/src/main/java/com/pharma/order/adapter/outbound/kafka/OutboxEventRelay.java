package com.pharma.order.adapter.outbound.kafka;

import com.pharma.order.domain.model.OutboxEvent;
import com.pharma.order.infrastructure.persistence.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxEventRelay {

    private final OutboxEventRepository outboxEventRepository;
    private final OrderEventProducer orderEventProducer;

    @Scheduled(fixedDelayString = "${outbox.poll.rate:1000}")
    @Transactional
    public void relayEvents() {
        List<OutboxEvent> events = outboxEventRepository.findUnpublishedEvents();
        if (events.isEmpty()) {
            return;
        }

        log.debug("Found {} unpublished events", events.size());
        for (OutboxEvent event : events) {
            try {
                // For this example, we assume aggregateType or eventType determines the topic
                // EventType maps to topics, e.g., "ORDER_CREATED" -> "pharma.order.created"
                String topic = determineTopic(event.getEventType());
                orderEventProducer.publishEvent(topic, event.getAggregateId(), event.getPayload());
                
                event.setPublished(true);
                event.setPublishedAt(LocalDateTime.now());
                outboxEventRepository.save(event);
            } catch (Exception e) {
                log.error("Failed to publish outbox event id: {}", event.getId(), e);
                // Will retry on next poll since published = false
            }
        }
    }

    private String determineTopic(String eventType) {
        return switch (eventType) {
            case "ORDER_CREATED" -> "pharma.order.created";
            case "ORDER_APPROVED" -> "pharma.order.approved";
            case "ORDER_FULFILLED" -> "pharma.order.fulfilled";
            case "ORDER_CANCELLED" -> "pharma.order.cancelled";
            case "ORDER_FAILED" -> "pharma.order.failed";
            default -> "pharma.order.unknown";
        };
    }
}
