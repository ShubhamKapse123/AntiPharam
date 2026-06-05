package com.pharma.order.application.saga;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharma.events.*;
import com.pharma.order.domain.model.*;
import com.pharma.order.infrastructure.persistence.OrderRepository;
import com.pharma.order.infrastructure.persistence.OutboxEventRepository;
import com.pharma.order.infrastructure.persistence.SagaStepRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Saga Orchestrator for the Order Fulfillment workflow.
 *
 * Flow: OrderCreated → ReserveInventory → ProcessPayment → SendNotification → OrderCompleted
 * Compensation: On failure, reverses completed steps in reverse order.
 *
 * Each saga step transition is persisted to DB + events published via the Transactional Outbox.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSagaOrchestrator {

    public static final String STEP_INVENTORY = "RESERVE_INVENTORY";
    public static final String STEP_PAYMENT = "PROCESS_PAYMENT";
    public static final String STEP_NOTIFICATION = "SEND_NOTIFICATION";

    private final SagaStepRepository sagaStepRepository;
    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    /**
     * Initialize saga steps for a new order.
     */
    @Transactional
    public void initializeSaga(Long orderId) {
        log.info("Initializing saga for orderId={}", orderId);

        sagaStepRepository.save(SagaStep.builder()
                .orderId(orderId).stepName(STEP_INVENTORY).stepOrder(1)
                .status(SagaStepStatus.PENDING).build());

        sagaStepRepository.save(SagaStep.builder()
                .orderId(orderId).stepName(STEP_PAYMENT).stepOrder(2)
                .status(SagaStepStatus.PENDING).build());

        sagaStepRepository.save(SagaStep.builder()
                .orderId(orderId).stepName(STEP_NOTIFICATION).stepOrder(3)
                .status(SagaStepStatus.PENDING).build());
    }

    /**
     * Start the saga — marks the first step (INVENTORY) as STARTED.
     * The order-service already publishes ORDER_CREATED via outbox,
     * which the inventory-service will consume.
     */
    @Transactional
    public void startSaga(Long orderId) {
        log.info("Starting saga for orderId={}", orderId);

        SagaStep inventoryStep = sagaStepRepository.findByOrderIdAndStepName(orderId, STEP_INVENTORY)
                .orElseThrow(() -> new IllegalStateException("Saga step not found: " + STEP_INVENTORY));

        inventoryStep.setStatus(SagaStepStatus.STARTED);
        inventoryStep.setStartedAt(LocalDateTime.now());
        sagaStepRepository.save(inventoryStep);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderId));
        order.setStatus(OrderStatus.PENDING);
        orderRepository.save(order);
    }

    /**
     * Called when inventory reservation succeeds.
     * Advances saga to the PAYMENT step.
     */
    @Transactional
    public void onInventoryReserved(Long orderId, InventoryReservedEvent event) {
        log.info("Saga onInventoryReserved orderId={}", orderId);

        // Complete inventory step
        SagaStep inventoryStep = getStep(orderId, STEP_INVENTORY);
        inventoryStep.setStatus(SagaStepStatus.COMPLETED);
        inventoryStep.setCompletedAt(LocalDateTime.now());
        inventoryStep.setCompensationData(toJson(event)); // Store for potential rollback
        sagaStepRepository.save(inventoryStep);

        // Start payment step
        SagaStep paymentStep = getStep(orderId, STEP_PAYMENT);
        paymentStep.setStatus(SagaStepStatus.STARTED);
        paymentStep.setStartedAt(LocalDateTime.now());
        sagaStepRepository.save(paymentStep);

        // Update order status
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderId));
        order.setStatus(OrderStatus.INVENTORY_RESERVED);
        orderRepository.save(order);

        // Publish event to trigger payment processing (via outbox)
        publishOutboxEvent(orderId.toString(), "Order", "INVENTORY_RESERVED",
                toJson(event));
    }

    /**
     * Called when inventory reservation fails.
     * Marks order as FAILED — no compensation needed since inventory was the first step.
     */
    @Transactional
    public void onInventoryReservationFailed(Long orderId, String reason) {
        log.info("Saga onInventoryReservationFailed orderId={} reason={}", orderId, reason);

        SagaStep inventoryStep = getStep(orderId, STEP_INVENTORY);
        inventoryStep.setStatus(SagaStepStatus.FAILED);
        inventoryStep.setCompletedAt(LocalDateTime.now());
        inventoryStep.setErrorMessage(reason);
        sagaStepRepository.save(inventoryStep);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderId));
        order.setStatus(OrderStatus.FAILED);
        orderRepository.save(order);

        publishOutboxEvent(orderId.toString(), "Order", "ORDER_FAILED",
                toJson(OrderFailedEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .orderId(orderId.toString())
                        .reason("Inventory reservation failed: " + reason)
                        .failedAt(LocalDateTime.now())
                        .build()));
    }

    /**
     * Called when payment processing succeeds.
     * Advances saga to the NOTIFICATION step.
     */
    @Transactional
    public void onPaymentCompleted(Long orderId, PaymentCompletedEvent event) {
        log.info("Saga onPaymentCompleted orderId={}", orderId);

        SagaStep paymentStep = getStep(orderId, STEP_PAYMENT);
        paymentStep.setStatus(SagaStepStatus.COMPLETED);
        paymentStep.setCompletedAt(LocalDateTime.now());
        paymentStep.setCompensationData(toJson(event));
        sagaStepRepository.save(paymentStep);

        // Start notification step
        SagaStep notificationStep = getStep(orderId, STEP_NOTIFICATION);
        notificationStep.setStatus(SagaStepStatus.STARTED);
        notificationStep.setStartedAt(LocalDateTime.now());
        sagaStepRepository.save(notificationStep);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderId));
        order.setStatus(OrderStatus.PAYMENT_COMPLETED);
        orderRepository.save(order);

        // Publish notification event
        OrderCompletedEvent completedEvent = OrderCompletedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(orderId.toString())
                .orderNo(order.getOrderNo())
                .patientId(order.getPatientId())
                .completedAt(LocalDateTime.now())
                .build();

        publishOutboxEvent(orderId.toString(), "Order", "ORDER_COMPLETED",
                toJson(completedEvent));

        // Mark notification as completed (fire-and-forget for notifications)
        notificationStep.setStatus(SagaStepStatus.COMPLETED);
        notificationStep.setCompletedAt(LocalDateTime.now());
        sagaStepRepository.save(notificationStep);

        // Final status
        order.setStatus(OrderStatus.APPROVED);
        orderRepository.save(order);

        log.info("Saga COMPLETED for orderId={}", orderId);
    }

    /**
     * Called when payment processing fails.
     * Triggers compensation: reverse inventory reservation.
     */
    @Transactional
    public void onPaymentFailed(Long orderId, PaymentFailedEvent event) {
        log.info("Saga onPaymentFailed orderId={} — starting compensation", orderId);

        SagaStep paymentStep = getStep(orderId, STEP_PAYMENT);
        paymentStep.setStatus(SagaStepStatus.FAILED);
        paymentStep.setCompletedAt(LocalDateTime.now());
        paymentStep.setErrorMessage(event.getReason());
        sagaStepRepository.save(paymentStep);

        // Compensate inventory
        SagaStep inventoryStep = getStep(orderId, STEP_INVENTORY);
        if (inventoryStep.getStatus() == SagaStepStatus.COMPLETED) {
            inventoryStep.setStatus(SagaStepStatus.COMPENSATING);
            sagaStepRepository.save(inventoryStep);

            InventoryCompensateCommand cmd = InventoryCompensateCommand.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(orderId.toString())
                    .reason("Payment failed: " + event.getReason())
                    .build();

            publishOutboxEvent(orderId.toString(), "Order", "INVENTORY_COMPENSATE",
                    toJson(cmd));

            inventoryStep.setStatus(SagaStepStatus.COMPENSATED);
            inventoryStep.setCompletedAt(LocalDateTime.now());
            sagaStepRepository.save(inventoryStep);
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderId));
        order.setStatus(OrderStatus.FAILED);
        orderRepository.save(order);

        publishOutboxEvent(orderId.toString(), "Order", "ORDER_FAILED",
                toJson(OrderFailedEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .orderId(orderId.toString())
                        .reason("Payment failed: " + event.getReason())
                        .failedAt(LocalDateTime.now())
                        .build()));

        log.info("Saga COMPENSATION COMPLETED for orderId={}", orderId);
    }

    // --- Helper methods ---

    private SagaStep getStep(Long orderId, String stepName) {
        return sagaStepRepository.findByOrderIdAndStepName(orderId, stepName)
                .orElseThrow(() -> new IllegalStateException(
                        "Saga step not found: " + stepName + " for orderId: " + orderId));
    }

    private void publishOutboxEvent(String aggregateId, String aggregateType,
                                     String eventType, String payload) {
        OutboxEvent outboxEvent = OutboxEvent.builder()
                .aggregateId(aggregateId)
                .aggregateType(aggregateType)
                .eventType(eventType)
                .payload(payload)
                .build();
        outboxEventRepository.save(outboxEvent);
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize object", e);
        }
    }
}
