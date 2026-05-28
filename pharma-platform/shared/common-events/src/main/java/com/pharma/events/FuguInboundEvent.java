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
public class FuguInboundEvent {
    private String eventId;
    private String fuguRefId;
    private String eventType;
    private String payload; // JSON payload
    private LocalDateTime receivedAt;
}
