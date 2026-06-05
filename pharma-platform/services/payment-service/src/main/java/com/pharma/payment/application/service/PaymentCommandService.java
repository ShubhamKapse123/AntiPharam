package com.pharma.payment.application.service;

import com.pharma.events.PaymentCompletedEvent;
import com.pharma.events.PaymentFailedEvent;
import com.pharma.payment.adapter.outbound.kafka.PaymentEventProducer;
import com.pharma.payment.application.port.out.PaymentGatewayPort;
import com.pharma.payment.application.port.out.PaymentGatewayPort.PaymentGatewayResult;
import com.pharma.payment.domain.model.Payment;
import com.pharma.payment.domain.model.PaymentStatus;
import com.pharma.payment.infrastructure.persistence.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentCommandService {

    private final PaymentRepository paymentRepository;
    private final PaymentGatewayPort paymentGatewayPort;
    private final PaymentEventProducer paymentEventProducer;

    @Transactional
    public void processPayment(String orderId, BigDecimal amount) {
        log.info("Processing payment for orderId={} amount={}", orderId, amount);

        Payment payment = Payment.builder()
                .orderId(orderId)
                .amount(amount)
                .status(PaymentStatus.PROCESSING)
                .build();
        payment = paymentRepository.save(payment);

        PaymentGatewayResult result = paymentGatewayPort.processPayment(orderId, amount);

        if (result.success()) {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setGatewayRef(result.gatewayRef());
            paymentRepository.save(payment);

            paymentEventProducer.publishPaymentCompleted(PaymentCompletedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(orderId)
                    .paymentId(payment.getId().toString())
                    .amount(amount)
                    .gatewayRef(result.gatewayRef())
                    .completedAt(LocalDateTime.now())
                    .build());

            log.info("Payment COMPLETED for orderId={} gatewayRef={}", orderId, result.gatewayRef());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(result.failureReason());
            paymentRepository.save(payment);

            paymentEventProducer.publishPaymentFailed(PaymentFailedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(orderId)
                    .paymentId(payment.getId().toString())
                    .reason(result.failureReason())
                    .failedAt(LocalDateTime.now())
                    .build());

            log.warn("Payment FAILED for orderId={} reason={}", orderId, result.failureReason());
        }
    }

    @Transactional
    public void refundPayment(String orderId, String reason) {
        log.info("Refunding payment for orderId={} reason={}", orderId, reason);

        paymentRepository.findByOrderId(orderId).ifPresent(payment -> {
            if (payment.getStatus() == PaymentStatus.COMPLETED && payment.getGatewayRef() != null) {
                paymentGatewayPort.refundPayment(payment.getGatewayRef(), payment.getAmount());
                payment.setStatus(PaymentStatus.REFUNDED);
                payment.setFailureReason("Refunded: " + reason);
                paymentRepository.save(payment);
                log.info("Payment REFUNDED for orderId={}", orderId);
            }
        });
    }
}
