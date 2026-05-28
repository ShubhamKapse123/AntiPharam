package com.pharma.fugu.application.port.out;

import com.pharma.fugu.domain.model.FuguEvent;

public interface EventPublisherPort {
    void publishInboundEvent(FuguEvent event);
}
