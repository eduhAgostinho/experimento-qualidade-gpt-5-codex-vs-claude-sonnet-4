package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.CustomerTier;
import java.time.OffsetDateTime;

public record CustomerResponse(Long id,
                               String name,
                               String email,
                               CustomerTier tier,
                               int loyaltyPoints,
                               OffsetDateTime createdAt) {
}
