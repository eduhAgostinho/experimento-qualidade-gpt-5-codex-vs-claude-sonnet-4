package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.response.OrderResponse;
import com.example.food_delivery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Order operations
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Creates a new order
     * @param request The create order request
     * @return ResponseEntity with OrderResponse
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("REST request to create order for customer ID: {}", request.getCustomerId());
        
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves an order by ID
     * @param id The order ID
     * @return ResponseEntity with OrderResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        log.info("REST request to get order by ID: {}", id);
        
        OrderResponse response = orderService.findOrderById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all orders with pagination
     * @param pageable Pagination parameters
     * @return ResponseEntity with Page of OrderResponse
     */
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("REST request to get all orders with pagination");
        
        Page<OrderResponse> response = orderService.findAllOrders(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Dispatches an order for delivery
     * @param id The order ID
     * @return ResponseEntity with updated OrderResponse
     */
    @PutMapping("/{id}/dispatch")
    public ResponseEntity<OrderResponse> dispatchOrder(@PathVariable Long id) {
        log.info("REST request to dispatch order ID: {}", id);
        
        OrderResponse response = orderService.dispatchOrder(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Delivers an order
     * @param id The order ID
     * @return ResponseEntity with updated OrderResponse
     */
    @PutMapping("/{id}/deliver")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable Long id) {
        log.info("REST request to deliver order ID: {}", id);
        
        OrderResponse response = orderService.deliverOrder(id);
        return ResponseEntity.ok(response);
    }
}