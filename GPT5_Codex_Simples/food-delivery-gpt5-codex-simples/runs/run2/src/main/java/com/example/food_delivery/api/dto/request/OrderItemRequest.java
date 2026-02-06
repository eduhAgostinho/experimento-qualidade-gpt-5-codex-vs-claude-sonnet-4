package com.example.food_delivery.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record OrderItemRequest(
        @NotBlank(message = "Nome do item é obrigatório") String name,
        @NotNull(message = "Preço do item é obrigatório")
        @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero") BigDecimal unitPrice,
        @Min(value = 1, message = "Quantidade mínima é 1") int quantity,
        List<@Valid OrderItemModifierRequest> modifiers
) {
}
