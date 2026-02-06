package com.example.food_delivery.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemResponse(
        Long id,
        String itemName,
        BigDecimal unitPrice,
        int quantity,
        List<OrderItemModifierResponse> modifiers,
        BigDecimal total
) {
}
