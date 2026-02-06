package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.OrderCreateRequest;
import com.example.food_delivery.api.dto.OrderResponse;
import com.example.food_delivery.api.mapper.OrderMapper;
import com.example.food_delivery.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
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
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody OrderCreateRequest request) {
        return orderMapper.toResponse(orderService.create(orderMapper.toCommand(request)));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orderMapper.toResponse(orderService.findById(id));
    }

    @GetMapping
    public List<OrderResponse> list() {
        return orderService.listAll().stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @PutMapping("/{id}/dispatch")
    public OrderResponse dispatch(@PathVariable Long id) {
        return orderMapper.toResponse(orderService.dispatch(id));
    }

    @PutMapping("/{id}/deliver")
    public OrderResponse deliver(@PathVariable Long id) {
        return orderMapper.toResponse(orderService.deliver(id));
    }
}
