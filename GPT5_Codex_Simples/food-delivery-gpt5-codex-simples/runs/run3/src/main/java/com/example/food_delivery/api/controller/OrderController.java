package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.CreateOrderRequest;
import com.example.food_delivery.api.dto.OrderDeliveryResponse;
import com.example.food_delivery.api.dto.OrderDispatchResponse;
import com.example.food_delivery.api.dto.OrderResponse;
import com.example.food_delivery.api.mapper.OrderMapper;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.domain.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@RequestBody @Valid CreateOrderRequest request) {
        CustomerOrder order = OrderMapper.toEntity(request);
        CustomerOrder saved = orderService.createOrder(order, request.customerId(), request.loyaltyPointsToRedeemOrZero());
        return OrderMapper.toResponse(saved);
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id) {
        return OrderMapper.toResponse(orderService.getOrder(id));
    }

    @PutMapping("/{id}/dispatch")
    public OrderDispatchResponse dispatch(@PathVariable Long id) {
        CustomerOrder order = orderService.markAsDispatched(id);
        return new OrderDispatchResponse(order.getId(), order.getStatus(), order.getPaymentStatus(), order.getDispatchedAt());
    }

    @PutMapping("/{id}/deliver")
    public OrderDeliveryResponse deliver(@PathVariable Long id) {
        CustomerOrder order = orderService.markAsDelivered(id);
        return new OrderDeliveryResponse(order.getId(), order.getStatus(), order.getPaymentStatus(), order.getDeliveredAt());
    }
}
