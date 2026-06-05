package com.pharma.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCompensateCommand {
    private String eventId;
    private String orderId;
    private Long drugId;
    private Integer quantity;
    private String reason;
}
