package com.example.food_delivery.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemResponse(
        Long id,
        String name,
        String description,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal unitTotalWithModifiers,
        BigDecimal total,
        List<OrderItemModifierResponse> modifiers
) {
}
