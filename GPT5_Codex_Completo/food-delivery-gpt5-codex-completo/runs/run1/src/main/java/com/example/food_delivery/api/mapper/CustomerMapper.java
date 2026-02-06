package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.customer.CustomerRequest;
import com.example.food_delivery.api.dto.customer.CustomerResponse;
import com.example.food_delivery.domain.customer.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequest request) {
        Customer customer = new Customer(request.name(), request.email(), request.phone());
        customer.setLoyaltyTier(request.loyaltyTierOrDefault());
        return customer;
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getLoyaltyTier(),
            customer.getLoyaltyPoints(),
            customer.isActive(),
            customer.getCreatedAt()
        );
    }
}
