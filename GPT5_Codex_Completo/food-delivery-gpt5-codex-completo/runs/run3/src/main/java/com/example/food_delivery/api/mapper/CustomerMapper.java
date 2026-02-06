package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.CustomerCreateRequest;
import com.example.food_delivery.api.dto.CustomerResponse;
import com.example.food_delivery.api.dto.CustomerSummaryResponse;
import com.example.food_delivery.domain.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerCreateRequest request) {
        return new Customer(request.getName(), request.getEmail(), request.getTier());
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getTier(),
                customer.getLoyaltyPoints(),
                customer.getCreatedAt());
    }

    public CustomerSummaryResponse toSummary(Customer customer) {
        return new CustomerSummaryResponse(customer.getId(), customer.getName(), customer.getTier());
    }
}
