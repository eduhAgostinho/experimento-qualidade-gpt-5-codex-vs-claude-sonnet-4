package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.CustomerRequest;
import com.example.food_delivery.api.dto.CustomerResponse;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import com.example.food_delivery.domain.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequest request) {
        if (request == null) {
            return null;
        }
        LoyaltyTier tier = request.loyaltyTier() == null ? LoyaltyTier.REGULAR : request.loyaltyTier();
        return Customer.builder()
                .name(request.name())
                .email(request.email())
                .loyaltyTier(tier)
                .build();
    }

    public CustomerResponse toResponse(Customer customer) {
        if (customer == null) {
            return null;
        }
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
