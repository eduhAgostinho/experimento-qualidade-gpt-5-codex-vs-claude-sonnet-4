package com.example.food_delivery.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemRequest(
        @NotBlank(message = "Nome do item é obrigatório") String name,
        String description,
        @NotNull(message = "Preço unitário é obrigatório") @DecimalMin(value = "0.00", inclusive = false, message = "Preço unitário deve ser maior que zero") BigDecimal unitPrice,
        @NotNull(message = "Quantidade é obrigatória") @Min(value = 1, message = "Quantidade deve ser pelo menos 1") Integer quantity,
        @Valid List<OrderItemModifierRequest> modifiers
) {
}
