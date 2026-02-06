package com.example.food_delivery.api.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record OrderItemModifierRequest(
        @NotBlank(message = "Descrição do modificador é obrigatória") String description,
        BigDecimal priceChange
) {
}
