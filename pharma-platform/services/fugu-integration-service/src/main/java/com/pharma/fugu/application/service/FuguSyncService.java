package com.pharma.fugu.application.service;

import com.pharma.fugu.application.port.in.FuguSyncUseCase;
import com.pharma.fugu.application.port.out.EventPublisherPort;
import com.pharma.fugu.application.port.out.FuguClientPort;
import com.pharma.fugu.domain.model.FuguEvent;
import com.pharma.fugu.domain.model.FuguSyncLog;
import com.pharma.fugu.infrastructure.persistence.FuguSyncLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FuguSyncService implements FuguSyncUseCase {

    private final EventPublisherPort eventPublisherPort;
    private final FuguClientPort fuguClientPort;
    private final FuguSyncLogRepository fuguSyncLogRepository;

    @Override
    @Transactional
    public void handleInboundEvent(FuguEvent event) {
        log.info("Handling inbound Fugu event: {}", event.getEventId());
        
        FuguSyncLog syncLog = FuguSyncLog.builder()
                .direction(FuguSyncLog.Direction.INBOUND)
                .fuguRefId(event.getEventId())
                .eventType(event.getEventType())
                .payload(event.getPayload())
                .status(FuguSyncLog.Status.SUCCESS)
                .build();
        
        try {
            eventPublisherPort.publishInboundEvent(event);
            fuguSyncLogRepository.save(syncLog);
        } catch (Exception e) {
            log.error("Failed to process inbound event", e);
            syncLog.setStatus(FuguSyncLog.Status.FAILED);
            fuguSyncLogRepository.save(syncLog);
            throw e;
        }
    }

    @Override
    @Transactional
    public void handleOutboundEvent(FuguEvent event) {
        log.info("Handling outbound Fugu event: {}", event.getEventId());

        FuguSyncLog syncLog = FuguSyncLog.builder()
                .direction(FuguSyncLog.Direction.OUTBOUND)
                .fuguRefId(event.getEventId())
                .eventType(event.getEventType())
                .payload(event.getPayload())
                .status(FuguSyncLog.Status.PENDING)
                .build();
        
        FuguSyncLog savedLog = fuguSyncLogRepository.save(syncLog);

        try {
            fuguClientPort.pushEventToFugu(event);
            savedLog.setStatus(FuguSyncLog.Status.SUCCESS);
            fuguSyncLogRepository.save(savedLog);
        } catch (Exception e) {
            log.error("Failed to push event to Fugu", e);
            savedLog.setStatus(FuguSyncLog.Status.FAILED);
            savedLog.setRetries(savedLog.getRetries() + 1);
            fuguSyncLogRepository.save(savedLog);
            throw e;
        }
    }
}
