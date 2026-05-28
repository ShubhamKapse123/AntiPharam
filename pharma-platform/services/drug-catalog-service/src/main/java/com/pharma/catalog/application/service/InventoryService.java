package com.pharma.catalog.application.service;

import com.pharma.catalog.adapter.outbound.kafka.InventoryEventProducer;
import com.pharma.catalog.domain.exception.DrugNotFoundException;
import com.pharma.catalog.domain.exception.InsufficientInventoryException;
import com.pharma.catalog.domain.model.Drug;
import com.pharma.catalog.domain.model.Inventory;
import com.pharma.catalog.infrastructure.persistence.DrugRepository;
import com.pharma.catalog.infrastructure.persistence.InventoryRepository;
import com.pharma.events.InventoryReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final DrugRepository drugRepository;
    private final InventoryEventProducer inventoryEventProducer;

    @Transactional
    public Mono<Void> reserveInventory(Long drugId, String orderId, Integer quantity) {
        log.info("START reserveInventory drugId={} orderId={} traceId={}", drugId, orderId, MDC.get("traceId"));
        return Mono.fromRunnable(() -> {
            Drug drug = drugRepository.findById(drugId)
                    .orElseThrow(() -> new DrugNotFoundException("Drug not found with id: " + drugId));

            Inventory inventory = inventoryRepository.findByDrugId(drugId)
                    .orElseThrow(() -> new InsufficientInventoryException("Inventory record not found for drugId: " + drugId));

            int availableQty = inventory.getQuantity() - inventory.getReservedQty();
            if (availableQty < quantity) {
                throw new InsufficientInventoryException("Not enough inventory. Available: " + availableQty + ", Requested: " + quantity);
            }

            inventory.setReservedQty(inventory.getReservedQty() + quantity);
            inventoryRepository.save(inventory);

            InventoryReservedEvent event = InventoryReservedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(orderId)
                    .drugCode(drug.getDrugCode())
                    .quantity(quantity)
                    .reservedAt(LocalDateTime.now())
                    .build();

            inventoryEventProducer.publishInventoryReservedEvent(event);

            log.info("END reserveInventory drugId={} traceId={}", drugId, MDC.get("traceId"));
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Transactional
    public Mono<Void> releaseInventory(Long drugId, String orderId, Integer quantity) {
        log.info("START releaseInventory drugId={} orderId={} traceId={}", drugId, orderId, MDC.get("traceId"));
        return Mono.fromRunnable(() -> {
            Drug drug = drugRepository.findById(drugId)
                    .orElseThrow(() -> new DrugNotFoundException("Drug not found with id: " + drugId));

            Inventory inventory = inventoryRepository.findByDrugId(drugId)
                    .orElseThrow(() -> new InsufficientInventoryException("Inventory record not found for drugId: " + drugId));

            if (inventory.getReservedQty() < quantity) {
                throw new InsufficientInventoryException("Cannot release more than reserved qty.");
            }

            inventory.setReservedQty(inventory.getReservedQty() - quantity);
            inventoryRepository.save(inventory);

            // Publish release event
            inventoryEventProducer.publishInventoryReleasedEvent(drug.getDrugCode(), "{\"orderId\":\"" + orderId + "\", \"quantity\":" + quantity + "}");

            log.info("END releaseInventory drugId={} traceId={}", drugId, MDC.get("traceId"));
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }
}
