package com.pharma.payment.adapter.inbound.kafka;

import com.pharma.events.InventoryReservedEvent;
import com.pharma.events.PaymentCompensateCommand;
import com.pharma.payment.application.service.PaymentCommandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final PaymentCommandService paymentCommandService;

    /**
     * Listens for INVENTORY_RESERVED events published by the order-service saga orchestrator.
     * This triggers payment processing as the next step in the saga.
     */
    @KafkaListener(topics = "pharma.inventory.reserved", groupId = "payment-service-group")
    public void consumeInventoryReserved(InventoryReservedEvent event, Acknowledgment acknowledgment) {
        log.info("Received InventoryReservedEvent for payment processing: orderId={}", event.getOrderId());

        try {
            // Calculate amount based on quantity (simplified - in real system, would look up price)
            BigDecimal amount = BigDecimal.valueOf(event.getQuantity() * 50.00); // Mock price
            paymentCommandService.processPayment(event.getOrderId(), amount);
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process payment for orderId={}", event.getOrderId(), e);
            throw new RuntimeException("Payment processing failed", e);
        }
    }

    /**
     * Listens for payment compensation commands (saga rollback).
     */
    @KafkaListener(topics = "pharma.payment.compensate", groupId = "payment-service-group")
    public void consumePaymentCompensate(PaymentCompensateCommand command, Acknowledgment acknowledgment) {
        log.info("Received PaymentCompensateCommand for orderId={}", command.getOrderId());

        try {
            paymentCommandService.refundPayment(command.getOrderId(), command.getReason());
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to compensate payment for orderId={}", command.getOrderId(), e);
            throw new RuntimeException("Payment compensation failed", e);
        }
    }
}
