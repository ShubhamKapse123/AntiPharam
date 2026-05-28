package com.pharma.catalog.adapter.inbound.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharma.catalog.application.service.DrugService;
import com.pharma.catalog.domain.model.Drug;
import com.pharma.events.FuguInboundEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FuguSyncConsumer {

    private final DrugService drugService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "pharma.fugu.events.inbound", groupId = "drug-catalog-group")
    public void consumeFuguEvent(FuguInboundEvent event, Acknowledgment acknowledgment) {
        log.info("Received Fugu Inbound Event: {}", event.getEventId());
        try {
            if ("DRUG_SYNC".equals(event.getEventType())) {
                Drug syncDrug = objectMapper.readValue(event.getPayload(), Drug.class);
                // Simple sync logic for demo
                drugService.createDrug(syncDrug).subscribe();
            }
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing Fugu event {}", event.getEventId(), e);
            // Will trigger retry and eventually DLT based on Kafka config
            throw new RuntimeException("Failed to process Fugu event", e);
        }
    }
}
