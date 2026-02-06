package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.CustomerRequest;
import com.example.food_delivery.api.dto.CustomerResponse;
import com.example.food_delivery.api.mapper.CustomerMapper;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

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
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request,
                                                           UriComponentsBuilder uriBuilder) {
        Customer customer = customerMapper.toEntity(request);
        Customer created = customerService.createCustomer(customer);
        CustomerResponse response = customerMapper.toResponse(created);
        URI location = uriBuilder.path("/api/v1/customers/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable Long id) {
        return customerMapper.toResponse(customerService.findById(id));
    }

    @GetMapping
    public List<CustomerResponse> listCustomers() {
        return customerService.findAll().stream()
                .map(customerMapper::toResponse)
                .toList();
    }
}
