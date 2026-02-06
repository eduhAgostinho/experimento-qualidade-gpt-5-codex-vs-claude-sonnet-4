package com.example.fooddelivery.api.mapper;

import com.example.fooddelivery.api.dto.request.CustomerCreateRequest;
import com.example.fooddelivery.api.dto.response.CustomerResponse;
import com.example.fooddelivery.api.dto.response.CustomerSummaryResponse;
import com.example.fooddelivery.domain.model.Customer;
import com.example.fooddelivery.domain.model.enumtype.LoyaltyTier;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerCreateRequest request) {
        LoyaltyTier tier = request.loyaltyTier() != null ? request.loyaltyTier() : LoyaltyTier.STANDARD;
        return Customer.builder()
                .name(request.name())
                .email(request.email())
                .loyaltyTier(tier)
                .loyaltyPoints(0)
                .build();
    }

    public CustomerResponse toResponse(Customer entity) {
        return new CustomerResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getLoyaltyTier(),
                entity.getLoyaltyPoints()
        );
    }

    public CustomerSummaryResponse toSummary(Customer entity) {
        return new CustomerSummaryResponse(entity.getId(), entity.getName(), entity.getLoyaltyTier());
    }
}
