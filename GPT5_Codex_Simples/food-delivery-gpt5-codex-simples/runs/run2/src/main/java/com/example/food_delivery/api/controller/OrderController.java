package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.request.OrderCreateRequest;
import com.example.food_delivery.api.dto.response.OrderResponse;
import com.example.food_delivery.api.mapper.OrderMapper;
import com.example.food_delivery.domain.model.Order;
import com.example.food_delivery.domain.service.OrderService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/orders")
@Validated
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderCreateRequest request) {
        Order order = orderMapper.toEntity(request);
        int pointsToUse = orderMapper.extractPointsToUse(request);
        Order saved = orderService.createOrder(order, pointsToUse);
        OrderResponse response = orderMapper.toResponse(saved);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> findAll() {
        var orders = orderService.findAll().stream()
                .map(orderMapper::toResponse)
                .toList();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findById(@PathVariable Long id) {
        var order = orderService.findById(id);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @PutMapping("/{id}/dispatch")
    public ResponseEntity<OrderResponse> dispatch(@PathVariable Long id) {
        var order = orderService.dispatchOrder(id);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @PutMapping("/{id}/deliver")
    public ResponseEntity<OrderResponse> deliver(@PathVariable Long id) {
        var order = orderService.deliverOrder(id);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }
}
