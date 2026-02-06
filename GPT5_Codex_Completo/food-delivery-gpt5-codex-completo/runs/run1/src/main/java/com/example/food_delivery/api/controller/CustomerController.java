package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.customer.CustomerRequest;
import com.example.food_delivery.api.dto.customer.CustomerResponse;
import com.example.food_delivery.api.mapper.CustomerMapper;
import com.example.food_delivery.domain.customer.Customer;
import com.example.food_delivery.service.CustomerService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    public CustomerController(CustomerService customerService, CustomerMapper customerMapper) {
        this.customerService = customerService;
        this.customerMapper = customerMapper;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        Customer customer = customerMapper.toEntity(request);
        Customer created = customerService.create(customer);
        CustomerResponse response = customerMapper.toResponse(created);
        return ResponseEntity.created(URI.create("/api/v1/customers/" + created.getId())).body(response);
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable UUID id) {
        return customerMapper.toResponse(customerService.get(id));
    }

    @GetMapping
    public List<CustomerResponse> listCustomers() {
        return customerService.listAll().stream()
            .map(customerMapper::toResponse)
            .toList();
    }
}
