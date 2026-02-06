package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.CreateCustomerRequest;
import com.example.food_delivery.api.dto.CustomerResponse;
import com.example.food_delivery.api.mapper.CustomerMapper;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@RequestBody @Valid CreateCustomerRequest request) {
        Customer customer = CustomerMapper.toEntity(request);
        Customer saved = customerService.register(customer);
        return CustomerMapper.toResponse(saved);
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable Long id) {
        return CustomerMapper.toResponse(customerService.findById(id));
    }

    @GetMapping
    public List<CustomerResponse> listAll() {
        return customerService.findAll().stream()
                .map(CustomerMapper::toResponse)
                .toList();
    }
}
