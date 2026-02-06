package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.service.CustomerService;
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
 * REST Controller for Customer operations
 */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Creates a new customer
     * @param request The create customer request
     * @return ResponseEntity with CustomerResponse
     */
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        log.info("REST request to create customer: {}", request.getEmail());
        
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves a customer by ID
     * @param id The customer ID
     * @return ResponseEntity with CustomerResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable Long id) {
        log.info("REST request to get customer by ID: {}", id);
        
        CustomerResponse response = customerService.findCustomerById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all customers with pagination
     * @param pageable Pagination parameters
     * @return ResponseEntity with Page of CustomerResponse
     */
    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> getAllCustomers(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("REST request to get all customers with pagination");
        
        Page<CustomerResponse> response = customerService.findAllCustomers(pageable);
        return ResponseEntity.ok(response);
    }
}