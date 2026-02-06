package com.example.fooddelivery.api.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemResponse(
        Long id,
        String name,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal itemTotal,
        List<OrderItemModifierResponse> modifiers
) {
}
