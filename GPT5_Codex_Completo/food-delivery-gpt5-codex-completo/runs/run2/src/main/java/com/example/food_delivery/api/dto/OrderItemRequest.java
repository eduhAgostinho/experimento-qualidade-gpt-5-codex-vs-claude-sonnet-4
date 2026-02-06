package com.example.food_delivery.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemRequest(
        @NotBlank(message = "Nome do item é obrigatório") String itemName,
        @NotNull(message = "Preço do item é obrigatório") @DecimalMin(value = "0.01", message = "Preço do item deve ser maior que zero") BigDecimal unitPrice,
        @Positive(message = "Quantidade deve ser maior que zero") int quantity,
        List<@Valid OrderItemModifierRequest> modifiers
) {
}
