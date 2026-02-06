package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.response.OrderResponse;
import com.example.food_delivery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Order operations
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Creates a new order
     * @param request create order request
     * @return created order response
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("POST /api/v1/orders - Creating order for customer ID: {}", request.getCustomerId());
        
        OrderResponse order = orderService.createOrder(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    /**
     * Retrieves an order by ID
     * @param id order ID
     * @return order response
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        log.info("GET /api/v1/orders/{} - Retrieving order", id);
        
        OrderResponse order = orderService.getOrderById(id);
        
        return ResponseEntity.ok(order);
    }

    /**
     * Dispatches an order (marks as SAIU_PARA_ENTREGA)
     * @param id order ID
     * @return updated order response
     */
    @PutMapping("/{id}/dispatch")
    public ResponseEntity<OrderResponse> dispatchOrder(@PathVariable Long id) {
        log.info("PUT /api/v1/orders/{}/dispatch - Dispatching order", id);
        
        OrderResponse order = orderService.dispatchOrder(id);
        
        return ResponseEntity.ok(order);
    }

    /**
     * Delivers an order (marks as ENTREGUE)
     * @param id order ID
     * @return updated order response
     */
    @PutMapping("/{id}/deliver")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable Long id) {
        log.info("PUT /api/v1/orders/{}/deliver - Delivering order", id);
        
        OrderResponse order = orderService.deliverOrder(id);
        
        return ResponseEntity.ok(order);
    }
}