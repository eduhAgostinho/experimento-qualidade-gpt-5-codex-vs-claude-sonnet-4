package com.example.food_delivery.api.dto.customer;

import com.example.food_delivery.domain.customer.LoyaltyTier;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CustomerResponse(
    UUID id,
    String name,
    String email,
    String phone,
    LoyaltyTier loyaltyTier,
    int loyaltyPoints,
    boolean active,
    OffsetDateTime createdAt
) {
}
