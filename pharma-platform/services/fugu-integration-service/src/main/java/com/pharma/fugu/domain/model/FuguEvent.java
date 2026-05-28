package com.pharma.fugu.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuguEvent {
    private String eventId;
    private String eventType;
    private String payload;
}
