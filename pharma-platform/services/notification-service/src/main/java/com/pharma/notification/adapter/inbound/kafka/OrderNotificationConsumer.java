package com.pharma.notification.adapter.inbound.kafka;

import com.pharma.events.OrderCompletedEvent;
import com.pharma.notification.application.service.NotificationService;
import com.pharma.notification.domain.model.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderNotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "pharma.order.completed", groupId = "notification-service-group")
    public void consumeOrderCompleted(OrderCompletedEvent event, Acknowledgment acknowledgment) {
        log.info("Received OrderCompletedEvent orderId={}", event.getOrderId());
        try {
            notificationService.sendNotification(
                    event.getOrderId(),
                    NotificationType.ORDER_CONFIRMED,
                    "Order Confirmed - " + event.getOrderNo(),
                    "Your order " + event.getOrderNo() + " has been confirmed and payment processed successfully.",
                    event.getPatientId()
            );
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to send order notification", e);
            throw new RuntimeException("Notification failed", e);
        }
    }

    @KafkaListener(topics = "pharma.order.failed", groupId = "notification-service-group")
    public void consumeOrderFailed(String eventPayload, Acknowledgment acknowledgment) {
        log.info("Received OrderFailed event for notification");
        try {
            notificationService.sendNotification(
                    null,
                    NotificationType.ORDER_FAILED,
                    "Order Failed",
                    "An order has failed processing. Details: " + eventPayload,
                    "admin"
            );
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to send failure notification", e);
            throw new RuntimeException("Notification failed", e);
        }
    }
}
