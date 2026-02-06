package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.order.CreateOrderRequest;
import com.example.food_delivery.api.dto.order.OrderResponse;
import com.example.food_delivery.api.mapper.OrderMapper;
import com.example.food_delivery.domain.order.CustomerOrder;
import com.example.food_delivery.service.order.OrderService;
import com.example.food_delivery.service.order.OrderService.OrderCreationCommand;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderCreationCommand command = orderMapper.toCommand(request);
        CustomerOrder order = orderService.createOrder(command);
        OrderResponse response = orderMapper.toResponse(order);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + order.getId())).body(response);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable UUID id) {
        return orderMapper.toResponse(orderService.getOrder(id));
    }

    @PutMapping("/{id}/dispatch")
    public OrderResponse dispatch(@PathVariable UUID id) {
        return orderMapper.toResponse(orderService.dispatch(id));
    }

    @PutMapping("/{id}/deliver")
    public OrderResponse deliver(@PathVariable UUID id) {
        return orderMapper.toResponse(orderService.deliver(id));
    }
}
