package com.pharma.order.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderFailedEvent {
    private String eventId;
    private String orderId;
    private String orderNo;
    private String reason;
    private LocalDateTime failedAt;
}
