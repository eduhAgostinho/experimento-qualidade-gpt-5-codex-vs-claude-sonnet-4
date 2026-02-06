package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST para gerenciamento de clientes
 */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Cria um novo cliente
     */
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        log.info("Recebida requisição para criar cliente: {}", request.getEmail());
        
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Busca cliente por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable Long id) {
        log.info("Recebida requisição para buscar cliente ID: {}", id);
        
        CustomerResponse response = customerService.findById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todos os clientes com paginação
     */
    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> getAllCustomers(Pageable pageable) {
        log.info("Recebida requisição para listar clientes com paginação: {}", pageable);
        
        Page<CustomerResponse> response = customerService.findAll(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca cliente por email
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<CustomerResponse> getCustomerByEmail(@PathVariable String email) {
        log.info("Recebida requisição para buscar cliente por email: {}", email);
        
        CustomerResponse response = customerService.findByEmail(email);
        return ResponseEntity.ok(response);
    }
}