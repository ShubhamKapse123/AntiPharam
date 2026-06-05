package com.pharma.payment.adapter.outbound.gateway;

import com.pharma.payment.application.port.out.PaymentGatewayPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;

/**
 * Mock Payment Gateway Adapter — simulates a 3rd-party payment provider.
 * Configurable failure rate for Saga compensation demos.
 * Circuit breaker protects against cascading failures.
 */
@Slf4j
@Component
public class MockPaymentGatewayAdapter implements PaymentGatewayPort {

    private final double failureRate;
    private final long processingDelayMs;
    private final Random random = new Random();

    public MockPaymentGatewayAdapter(
            @Value("${payment.gateway.failure-rate:0.2}") double failureRate,
            @Value("${payment.gateway.processing-delay-ms:500}") long processingDelayMs) {
        this.failureRate = failureRate;
        this.processingDelayMs = processingDelayMs;
    }

    @Override
    @CircuitBreaker(name = "paymentGateway", fallbackMethod = "fallbackProcessPayment")
    public PaymentGatewayResult processPayment(String orderId, BigDecimal amount) {
        log.info("Processing payment for orderId={} amount={}", orderId, amount);

        // Simulate processing delay
        try {
            Thread.sleep(processingDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simulate random failure based on configured rate
        if (random.nextDouble() < failureRate) {
            log.warn("Payment FAILED (simulated) for orderId={}", orderId);
            return new PaymentGatewayResult(false, null, "Payment declined by gateway (simulated)");
        }

        String gatewayRef = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("Payment SUCCESSFUL for orderId={} gatewayRef={}", orderId, gatewayRef);
        return new PaymentGatewayResult(true, gatewayRef, null);
    }

    @Override
    public void refundPayment(String gatewayRef, BigDecimal amount) {
        log.info("Refunding payment gatewayRef={} amount={}", gatewayRef, amount);
        // Simulate refund processing
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Refund SUCCESSFUL for gatewayRef={}", gatewayRef);
    }

    public PaymentGatewayResult fallbackProcessPayment(String orderId, BigDecimal amount, Throwable t) {
        log.warn("Payment gateway circuit breaker OPEN — fallback for orderId={}", orderId);
        return new PaymentGatewayResult(false, null, "Payment gateway unavailable: " + t.getMessage());
    }
}
