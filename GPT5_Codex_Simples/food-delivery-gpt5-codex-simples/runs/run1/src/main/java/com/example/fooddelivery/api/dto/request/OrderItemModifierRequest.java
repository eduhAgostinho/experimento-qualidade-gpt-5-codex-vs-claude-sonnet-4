package com.example.fooddelivery.api.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record OrderItemModifierRequest(
        @NotBlank(message = "Descrição do modificador é obrigatória") String description,
        @DecimalMin(value = "0.00", inclusive = true, message = "Preço do modificador deve ser positivo") BigDecimal price
) {
}
