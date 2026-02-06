package com.example.food_delivery.api.dto.order;

import java.math.BigDecimal;

public record OrderItemModifierResponse(
    Long id,
    String name,
    BigDecimal priceImpact
) {
}
