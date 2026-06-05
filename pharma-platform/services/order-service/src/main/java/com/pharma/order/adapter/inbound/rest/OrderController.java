package com.pharma.order.adapter.inbound.rest;

import com.pharma.order.application.command.CreateOrderCommand;
import com.pharma.order.application.port.in.OrderUseCase;
import com.pharma.order.application.service.OrderQueryService;
import com.pharma.order.domain.model.Order;
import com.pharma.order.domain.model.SagaStep;
import com.pharma.order.infrastructure.persistence.OrderRepository;
import com.pharma.order.infrastructure.persistence.SagaStepRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderUseCase orderUseCase;
    private final OrderQueryService orderQueryService;
    private final OrderRepository orderRepository;
    private final SagaStepRepository sagaStepRepository;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderCommand command) {
        log.info("POST /api/v1/orders - orderNo={}", command.getOrderNo());
        Order order = orderUseCase.createOrder(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        log.info("GET /api/v1/orders/{}", id);
        Order order = orderQueryService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/by-order-no/{orderNo}")
    public ResponseEntity<Order> getOrderByOrderNo(@PathVariable String orderNo) {
        log.info("GET /api/v1/orders/by-order-no/{}", orderNo);
        Order order = orderQueryService.getOrderByOrderNo(orderNo);
        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<Page<Order>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        log.info("GET /api/v1/orders page={} size={}", page, size);
        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        Page<Order> orders = orderRepository.findAll(pageRequest);
        return ResponseEntity.ok(orders);
    }

    /**
     * Get saga step details for an order — the interview showpiece!
     * Shows the complete saga execution history with step states, timestamps, and compensation data.
     */
    @GetMapping("/{id}/saga-steps")
    public ResponseEntity<List<SagaStep>> getSagaSteps(@PathVariable Long id) {
        log.info("GET /api/v1/orders/{}/saga-steps", id);
        List<SagaStep> steps = sagaStepRepository.findByOrderIdOrderByStepOrderAsc(id);
        return ResponseEntity.ok(steps);
    }
}
