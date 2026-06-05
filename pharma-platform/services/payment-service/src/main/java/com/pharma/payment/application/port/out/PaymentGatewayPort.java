package com.pharma.payment.application.port.out;

import java.math.BigDecimal;

/**
 * Outbound port for payment gateway integration (Hexagonal Architecture).
 * Strategy pattern — can be swapped from Mock to Stripe/Razorpay.
 */
public interface PaymentGatewayPort {
    PaymentGatewayResult processPayment(String orderId, BigDecimal amount);
    void refundPayment(String gatewayRef, BigDecimal amount);

    record PaymentGatewayResult(boolean success, String gatewayRef, String failureReason) {}
}
