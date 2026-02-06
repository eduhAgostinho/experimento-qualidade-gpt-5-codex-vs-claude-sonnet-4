package com.example.food_delivery.api.dto.response;

import com.example.food_delivery.domain.model.LoyaltyTier;

public record CustomerSummaryResponse(
        Long id,
        String name,
        LoyaltyTier loyaltyTier
) {
}
