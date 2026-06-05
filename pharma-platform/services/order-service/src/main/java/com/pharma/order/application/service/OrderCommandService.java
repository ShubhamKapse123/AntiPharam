package com.pharma.order.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharma.events.OrderCreatedEvent;
import com.pharma.order.application.command.CreateOrderCommand;
import com.pharma.order.application.port.in.OrderUseCase;
import com.pharma.order.application.saga.OrderSagaOrchestrator;
import com.pharma.order.domain.exception.DuplicateOrderException;
import com.pharma.order.domain.model.Order;
import com.pharma.order.domain.model.OrderItem;
import com.pharma.order.domain.model.OrderStatus;
import com.pharma.order.domain.model.OutboxEvent;
import com.pharma.order.infrastructure.persistence.OrderRepository;
import com.pharma.order.infrastructure.persistence.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderCommandService implements OrderUseCase {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final OrderSagaOrchestrator sagaOrchestrator;

    @Override
    @Transactional
    public Order createOrder(CreateOrderCommand cmd) {
        log.info("START createOrder id={} traceId={}", cmd.getOrderNo(), MDC.get("traceId"));

        orderRepository.findByOrderNo(cmd.getOrderNo()).ifPresent(o -> {
            throw new DuplicateOrderException("Order already exists with orderNo: " + cmd.getOrderNo());
        });

        Order order = Order.builder()
                .orderNo(cmd.getOrderNo())
                .patientId(cmd.getPatientId())
                .status(OrderStatus.PENDING)
                .build();

        for (CreateOrderCommand.Item itemDto : cmd.getItems()) {
            OrderItem item = OrderItem.builder()
                    .drugId(itemDto.getDrugId())
                    .quantity(itemDto.getQuantity())
                    .unitPrice(itemDto.getUnitPrice())
                    .build();
            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(savedOrder.getId().toString())
                .orderNo(savedOrder.getOrderNo())
                .patientId(savedOrder.getPatientId())
                .createdAt(savedOrder.getCreatedAt())
                .build();

        try {
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .aggregateId(savedOrder.getId().toString())
                    .aggregateType("Order")
                    .eventType("ORDER_CREATED")
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxEventRepository.save(outboxEvent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize OrderCreatedEvent", e);
        }

        // Initialize and start the Saga
        sagaOrchestrator.initializeSaga(savedOrder.getId());
        sagaOrchestrator.startSaga(savedOrder.getId());

        log.info("END createOrder id={} sagaStarted=true traceId={}", cmd.getOrderNo(), MDC.get("traceId"));
        return savedOrder;
    }
}

