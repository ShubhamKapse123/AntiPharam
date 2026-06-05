package com.pharma.payment.adapter.outbound.kafka;

import com.pharma.events.PaymentCompletedEvent;
import com.pharma.events.PaymentFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPaymentCompleted(PaymentCompletedEvent event) {
        log.info("Publishing PaymentCompletedEvent orderId={}", event.getOrderId());
        kafkaTemplate.send("pharma.payment.completed", event.getOrderId(), event);
    }

    public void publishPaymentFailed(PaymentFailedEvent event) {
        log.info("Publishing PaymentFailedEvent orderId={}", event.getOrderId());
        kafkaTemplate.send("pharma.payment.failed", event.getOrderId(), event);
    }
}
