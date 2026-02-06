package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.OrderCreateRequest;
import com.example.food_delivery.api.dto.OrderResponse;
import com.example.food_delivery.api.mapper.OrderMapper;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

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
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderCreateRequest request,
                                                     UriComponentsBuilder uriBuilder) {
        CustomerOrder order = orderService.createOrder(orderMapper.toCommand(request));
        OrderResponse response = orderMapper.toResponse(order);
        URI location = uriBuilder.path("/api/v1/orders/{id}").buildAndExpand(order.getId()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable Long id) {
        return orderMapper.toResponse(orderService.findOrder(id));
    }

    @PutMapping("/{id}/dispatch")
    public OrderResponse dispatch(@PathVariable Long id) {
        return orderMapper.toResponse(orderService.dispatchOrder(id));
    }

    @PutMapping("/{id}/deliver")
    public OrderResponse deliver(@PathVariable Long id) {
        return orderMapper.toResponse(orderService.deliverOrder(id));
    }
}
