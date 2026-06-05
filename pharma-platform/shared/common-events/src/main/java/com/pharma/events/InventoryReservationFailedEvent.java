package com.pharma.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReservationFailedEvent {
    private String eventId;
    private String orderId;
    private String drugCode;
    private Integer quantity;
    private String reason;
    private LocalDateTime failedAt;
}
