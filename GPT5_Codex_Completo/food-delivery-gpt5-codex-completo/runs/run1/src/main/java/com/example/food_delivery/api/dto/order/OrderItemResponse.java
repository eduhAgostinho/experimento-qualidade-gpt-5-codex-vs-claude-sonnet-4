package com.example.food_delivery.api.dto.order;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemResponse(
    Long id,
    String name,
    BigDecimal unitPrice,
    int quantity,
    BigDecimal lineTotal,
    List<OrderItemModifierResponse> modifiers
) {
}
