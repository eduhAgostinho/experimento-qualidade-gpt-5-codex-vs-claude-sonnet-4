package com.example.fooddelivery.api.dto.response;

import java.math.BigDecimal;

public record OrderItemModifierResponse(
        Long id,
        String description,
        BigDecimal price
) {
}
