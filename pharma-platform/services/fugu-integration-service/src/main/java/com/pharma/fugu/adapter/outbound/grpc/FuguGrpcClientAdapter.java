package com.pharma.fugu.adapter.outbound.grpc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharma.fugu.application.port.out.FuguClientPort;
import com.pharma.fugu.domain.exception.FuguConnectionException;
import com.pharma.fugu.domain.model.FuguEvent;
import com.pharma.fugu.grpc.DrugSyncRequest;
import com.pharma.fugu.grpc.FuguServiceGrpc;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

/**
 * gRPC client adapter with full Resilience4j pattern stack:
 * - @Retry: exponential backoff with max 3 attempts
 * - @CircuitBreaker: opens after 50% failure rate in 10-call window
 * - @Bulkhead: limits concurrent gRPC calls to prevent thread exhaustion
 *
 * Execution order: Retry → CircuitBreaker → Bulkhead (outermost to innermost)
 */
@Slf4j
@Component
public class FuguGrpcClientAdapter implements FuguClientPort {

    @GrpcClient("fugu")
    private FuguServiceGrpc.FuguServiceBlockingStub fuguStub;

    private final ObjectMapper objectMapper;

    public FuguGrpcClientAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    @Retry(name = "fuguClient", fallbackMethod = "retryFallback")
    @CircuitBreaker(name = "fuguClient", fallbackMethod = "fallbackPushEvent")
    @Bulkhead(name = "fuguClient")
    public void pushEventToFugu(FuguEvent event) {
        log.info("Pushing event {} to Fugu via gRPC", event.getEventId());

        try {
            if ("DRUG_SYNC".equals(event.getEventType())) {
                JsonNode root = objectMapper.readTree(event.getPayload());
                DrugSyncRequest request = DrugSyncRequest.newBuilder()
                        .setDrugCode(root.path("drugCode").asText())
                        .setName(root.path("name").asText())
                        .setCategory(root.path("category").asText())
                        .setManufacturerId(root.path("manufacturerId").asText())
                        .build();

                fuguStub.syncDrug(request);
            }
            // Add other event types here like INVENTORY_UPDATE
        } catch (Exception e) {
            log.error("Failed to push event to Fugu", e);
            throw new FuguConnectionException("gRPC call to Fugu failed", e);
        }
    }

    public void retryFallback(FuguEvent event, Throwable t) {
        log.warn("Retry exhausted for pushEventToFugu eventId: {} — delegating to circuit breaker. Error: {}",
                event.getEventId(), t.getMessage());
        throw new FuguConnectionException("All retry attempts failed for Fugu call", t);
    }

    public void fallbackPushEvent(FuguEvent event, Throwable t) {
        log.warn("Circuit breaker fallback triggered for pushEventToFugu eventId: {} due to: {}",
                event.getEventId(), t.getMessage());
        throw new FuguConnectionException("Fugu system unavailable, circuit breaker open or call failed", t);
    }
}

