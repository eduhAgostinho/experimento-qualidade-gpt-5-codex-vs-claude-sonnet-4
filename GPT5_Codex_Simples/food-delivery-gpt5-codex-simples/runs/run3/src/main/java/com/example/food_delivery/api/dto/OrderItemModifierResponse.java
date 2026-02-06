package com.example.food_delivery.api.dto;

import java.math.BigDecimal;

public record OrderItemModifierResponse(
        Long id,
        String description,
        BigDecimal priceChange
) {
}
