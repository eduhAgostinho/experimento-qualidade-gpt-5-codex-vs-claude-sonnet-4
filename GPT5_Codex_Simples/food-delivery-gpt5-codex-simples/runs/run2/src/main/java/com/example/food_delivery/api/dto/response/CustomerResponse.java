package com.example.food_delivery.api.dto.response;

import com.example.food_delivery.domain.model.LoyaltyTier;
import java.time.OffsetDateTime;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        LoyaltyTier loyaltyTier,
        int loyaltyPoints,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
