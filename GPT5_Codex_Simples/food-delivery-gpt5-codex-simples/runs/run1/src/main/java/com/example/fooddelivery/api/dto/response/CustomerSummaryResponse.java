package com.example.fooddelivery.api.dto.response;

import com.example.fooddelivery.domain.model.enumtype.LoyaltyTier;

public record CustomerSummaryResponse(
        Long id,
        String name,
        LoyaltyTier loyaltyTier
) {
}
