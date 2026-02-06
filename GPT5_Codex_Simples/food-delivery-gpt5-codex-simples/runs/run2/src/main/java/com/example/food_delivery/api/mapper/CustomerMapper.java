package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.request.CustomerRequest;
import com.example.food_delivery.api.dto.response.CustomerResponse;
import com.example.food_delivery.api.dto.response.CustomerSummaryResponse;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.LoyaltyTier;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setLoyaltyTier(request.loyaltyTier() != null ? request.loyaltyTier() : LoyaltyTier.REGULAR);
        return customer;
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getLoyaltyTier(),
                customer.getLoyaltyPoints(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }

    public CustomerSummaryResponse toSummary(Customer customer) {
        return new CustomerSummaryResponse(
                customer.getId(),
                customer.getName(),
                customer.getLoyaltyTier()
        );
    }
}
