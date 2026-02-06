package com.example.food_delivery.api.dto.request;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

public record OrderItemModifierRequest(
        @NotBlank(message = "Descrição do modificador é obrigatória") String description,
        @DecimalMin(value = "0.00", message = "Impacto no preço deve ser positivo") BigDecimal priceImpact
) {
}
