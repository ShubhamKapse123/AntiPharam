package com.pharma.fugu.adapter.inbound.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharma.fugu.application.port.in.FuguSyncUseCase;
import com.pharma.fugu.domain.model.FuguEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FuguOutboundEventConsumer {

    private final FuguSyncUseCase fuguSyncUseCase;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "pharma.fugu.events.outbound", groupId = "fugu-service-group")
    public void consumeOutboundEvent(String payloadJson, Acknowledgment acknowledgment) {
        log.info("Received outbound event to push to Fugu");
        try {
            JsonNode rootNode = objectMapper.readTree(payloadJson);
            
            FuguEvent event = FuguEvent.builder()
                    .eventId(rootNode.path("eventId").asText())
                    .eventType(rootNode.path("eventType").asText())
                    .payload(payloadJson)
                    .build();

            fuguSyncUseCase.handleOutboundEvent(event);

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process outbound event", e);
            throw new RuntimeException("Error processing outbound event", e);
        }
    }
}
