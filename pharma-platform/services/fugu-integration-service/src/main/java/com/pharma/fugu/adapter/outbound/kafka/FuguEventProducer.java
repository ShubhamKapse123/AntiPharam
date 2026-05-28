package com.pharma.fugu.adapter.outbound.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharma.events.FuguInboundEvent;
import com.pharma.fugu.application.port.out.EventPublisherPort;
import com.pharma.fugu.domain.model.FuguEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class FuguEventProducer implements EventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishInboundEvent(FuguEvent event) {
        try {
            FuguInboundEvent sharedEvent = FuguInboundEvent.builder()
                    .eventId(event.getEventId())
                    .fuguRefId(event.getEventId()) // using eventId as ref for demo
                    .eventType(event.getEventType())
                    .payload(event.getPayload())
                    .receivedAt(LocalDateTime.now())
                    .build();

            String payloadJson = objectMapper.writeValueAsString(sharedEvent);
            log.info("Publishing FuguInboundEvent: {}", event.getEventId());
            kafkaTemplate.send("pharma.fugu.events.inbound", event.getEventId(), payloadJson);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize FuguInboundEvent", e);
        }
    }
}
