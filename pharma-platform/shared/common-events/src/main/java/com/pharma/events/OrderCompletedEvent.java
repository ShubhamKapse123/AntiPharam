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
public class OrderCompletedEvent {
    private String eventId;
    private String orderId;
    private String orderNo;
    private String patientId;
    private LocalDateTime completedAt;
}
