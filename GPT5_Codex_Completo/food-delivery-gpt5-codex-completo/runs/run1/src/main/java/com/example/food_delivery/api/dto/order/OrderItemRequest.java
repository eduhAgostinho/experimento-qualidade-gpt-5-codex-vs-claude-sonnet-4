package com.example.food_delivery.api.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

public record OrderItemRequest(
    @NotBlank(message = "Item name is required")
    String name,

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Unit price cannot be negative")
    BigDecimal unitPrice,

    @Positive(message = "Quantity must be greater than zero")
    int quantity,

    List<@Valid OrderItemModifierRequest> modifiers
) {
}
