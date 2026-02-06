package com.example.food_delivery.api.dto;

public record CustomerSummaryResponse(
        Long id,
        String name,
        String email
) {
}
