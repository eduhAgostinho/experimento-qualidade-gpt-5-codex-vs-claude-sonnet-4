package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Customer operations
 */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Creates a new customer
     * @param request create customer request
     * @return created customer response
     */
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        log.info("POST /api/v1/customers - Creating customer with email: {}", request.getEmail());
        
        CustomerResponse customer = customerService.createCustomer(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    /**
     * Retrieves a customer by ID
     * @param id customer ID
     * @return customer response
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        log.info("GET /api/v1/customers/{} - Retrieving customer", id);
        
        CustomerResponse customer = customerService.getCustomerById(id);
        
        return ResponseEntity.ok(customer);
    }

    /**
     * Retrieves all customers
     * @return list of customer responses
     */
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        log.info("GET /api/v1/customers - Retrieving all customers");
        
        List<CustomerResponse> customers = customerService.getAllCustomers();
        
        return ResponseEntity.ok(customers);
    }
}