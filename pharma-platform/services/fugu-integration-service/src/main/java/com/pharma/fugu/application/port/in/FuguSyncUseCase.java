package com.pharma.fugu.application.port.in;

import com.pharma.fugu.domain.model.FuguEvent;

public interface FuguSyncUseCase {
    void handleInboundEvent(FuguEvent event);
    void handleOutboundEvent(FuguEvent event);
}
