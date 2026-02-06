package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.CustomerTier;

public record CustomerSummaryResponse(Long id, String name, CustomerTier tier) {
}
