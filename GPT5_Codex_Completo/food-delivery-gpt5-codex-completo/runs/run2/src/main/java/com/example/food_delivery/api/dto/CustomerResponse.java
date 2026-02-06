package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.enums.LoyaltyTier;

import java.time.OffsetDateTime;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        LoyaltyTier loyaltyTier,
        int loyaltyPoints,
        OffsetDateTime createdAt
) {
}
