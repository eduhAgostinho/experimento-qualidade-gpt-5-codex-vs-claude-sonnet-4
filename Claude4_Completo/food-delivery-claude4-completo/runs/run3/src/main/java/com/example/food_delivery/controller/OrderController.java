package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.response.OrderResponse;
import com.example.food_delivery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST para gerenciamento de pedidos
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Cria um novo pedido
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        log.info("Recebida requisição para criar pedido para cliente ID: {}", request.getCustomerId());
        
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Busca pedido por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        log.info("Recebida requisição para buscar pedido ID: {}", id);
        
        OrderResponse response = orderService.findById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todos os pedidos com paginação
     */
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(Pageable pageable) {
        log.info("Recebida requisição para listar pedidos com paginação: {}", pageable);
        
        Page<OrderResponse> response = orderService.findAll(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Despacha pedido (muda status para SAIU_PARA_ENTREGA)
     */
    @PutMapping("/{id}/dispatch")
    public ResponseEntity<OrderResponse> dispatchOrder(@PathVariable Long id) {
        log.info("Recebida requisição para despachar pedido ID: {}", id);
        
        OrderResponse response = orderService.dispatchOrder(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Entrega pedido (muda status para ENTREGUE)
     */
    @PutMapping("/{id}/deliver")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable Long id) {
        log.info("Recebida requisição para entregar pedido ID: {}", id);
        
        OrderResponse response = orderService.deliverOrder(id);
        return ResponseEntity.ok(response);
    }
}