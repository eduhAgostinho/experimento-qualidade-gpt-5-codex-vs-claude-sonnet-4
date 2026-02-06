package com.example.fooddelivery.api.dto.response;

import com.example.fooddelivery.domain.model.enumtype.LoyaltyTier;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        LoyaltyTier loyaltyTier,
        int loyaltyPoints
) {
}
