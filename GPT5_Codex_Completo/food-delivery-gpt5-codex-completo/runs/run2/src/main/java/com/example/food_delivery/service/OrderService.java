package com.example.food_delivery.service;

import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.service.command.OrderCreationCommand;

public interface OrderService {

    CustomerOrder createOrder(OrderCreationCommand command);

    CustomerOrder findOrder(Long orderId);

    CustomerOrder dispatchOrder(Long orderId);

    CustomerOrder deliverOrder(Long orderId);
}
