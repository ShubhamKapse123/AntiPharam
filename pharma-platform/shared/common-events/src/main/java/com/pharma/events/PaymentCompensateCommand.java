package com.pharma.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCompensateCommand {
    private String eventId;
    private String orderId;
    private String paymentId;
    private BigDecimal amount;
    private String reason;
}
