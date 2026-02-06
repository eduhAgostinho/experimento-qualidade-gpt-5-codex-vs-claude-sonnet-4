package com.example.food_delivery.api.dto.order;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record OrderItemModifierRequest(
    @NotBlank(message = "Modifier name is required")
    String name,

    @NotNull(message = "Modifier price impact is required")
    @DecimalMin(value = "0.00", message = "Modifier price impact cannot be negative")
    BigDecimal priceImpact
) {
}
