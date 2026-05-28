package com.pharma.order.application.port.in;

import com.pharma.order.application.command.CreateOrderCommand;
import com.pharma.order.domain.model.Order;

public interface OrderUseCase {
    Order createOrder(CreateOrderCommand command);
}
