package com.pharma.fugu.adapter.inbound.grpc;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharma.fugu.application.port.in.FuguSyncUseCase;
import com.pharma.fugu.domain.model.FuguEvent;
import com.pharma.fugu.grpc.DrugSyncRequest;
import com.pharma.fugu.grpc.DrugSyncResponse;
import com.pharma.fugu.grpc.FuguAckResponse;
import com.pharma.fugu.grpc.FuguServiceGrpc;
import com.pharma.fugu.grpc.InventoryUpdateEvent;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.UUID;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class FuguGrpcServerAdapter extends FuguServiceGrpc.FuguServiceImplBase {

    private final FuguSyncUseCase fuguSyncUseCase;
    private final ObjectMapper objectMapper;

    @Override
    public void syncDrug(DrugSyncRequest request, StreamObserver<DrugSyncResponse> responseObserver) {
        log.info("Received gRPC syncDrug request for code: {}", request.getDrugCode());

        try {
            FuguEvent event = FuguEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("DRUG_SYNC")
                    .payload(objectMapper.writeValueAsString(request))
                    .build();

            fuguSyncUseCase.handleInboundEvent(event);

            DrugSyncResponse response = DrugSyncResponse.newBuilder()
                    .setSyncId(event.getEventId())
                    .setStatus("SUCCESS")
                    .setMessage("Drug synced successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (JsonProcessingException e) {
            log.error("Error serializing request", e);
            responseObserver.onError(io.grpc.Status.INTERNAL.withDescription("Serialization error").asRuntimeException());
        } catch (Exception e) {
            log.error("Error processing syncDrug", e);
            responseObserver.onError(io.grpc.Status.INTERNAL.withDescription("Internal error").asRuntimeException());
        }
    }

    @Override
    public void updateInventory(InventoryUpdateEvent request, StreamObserver<FuguAckResponse> responseObserver) {
        log.info("Received gRPC updateInventory request for code: {}", request.getDrugCode());

        try {
            FuguEvent event = FuguEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("INVENTORY_UPDATE")
                    .payload(objectMapper.writeValueAsString(request))
                    .build();

            fuguSyncUseCase.handleInboundEvent(event);

            FuguAckResponse response = FuguAckResponse.newBuilder()
                    .setEventId(event.getEventId())
                    .setSuccess(true)
                    .setMessage("Inventory update received")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Error processing updateInventory", e);
            responseObserver.onError(io.grpc.Status.INTERNAL.withDescription("Internal error").asRuntimeException());
        }
    }
}
