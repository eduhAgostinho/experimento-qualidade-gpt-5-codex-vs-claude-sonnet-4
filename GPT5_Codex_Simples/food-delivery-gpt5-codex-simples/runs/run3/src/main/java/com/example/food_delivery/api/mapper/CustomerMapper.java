package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.CreateCustomerRequest;
import com.example.food_delivery.api.dto.CustomerResponse;
import com.example.food_delivery.domain.model.Customer;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static Customer toEntity(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        if (request.loyaltyTier() != null) {
            customer.setLoyaltyTier(request.loyaltyTier());
        }
        return customer;
    }

    public static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getLoyaltyTier(),
                customer.getLoyaltyPoints(),
                customer.getCreatedAt()
        );
    }
}
