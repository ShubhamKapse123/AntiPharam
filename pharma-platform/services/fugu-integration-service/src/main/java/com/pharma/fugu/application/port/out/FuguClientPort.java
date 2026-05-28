package com.pharma.fugu.application.port.out;

import com.pharma.fugu.domain.model.FuguEvent;

public interface FuguClientPort {
    void pushEventToFugu(FuguEvent event);
}
