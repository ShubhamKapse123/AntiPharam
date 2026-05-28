package com.pharma.catalog.adapter.inbound.rest;

import com.pharma.catalog.application.service.InventoryService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/reserve")
    public Mono<ResponseEntity<Void>> reserveInventory(@RequestBody InventoryRequest request) {
        return inventoryService.reserveInventory(request.getDrugId(), request.getOrderId(), request.getQuantity())
                .then(Mono.just(ResponseEntity.ok().build()));
    }

    @PostMapping("/release")
    public Mono<ResponseEntity<Void>> releaseInventory(@RequestBody InventoryRequest request) {
        return inventoryService.releaseInventory(request.getDrugId(), request.getOrderId(), request.getQuantity())
                .then(Mono.just(ResponseEntity.ok().build()));
    }

    @Data
    public static class InventoryRequest {
        private Long drugId;
        private String orderId;
        private Integer quantity;
    }
}
