package com.example.fooddelivery.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record OrderItemRequest(
        @NotBlank(message = "Nome do item é obrigatório") String name,
        @NotNull(message = "Preço unitário é obrigatório")
        @DecimalMin(value = "0.00", inclusive = true, message = "Preço unitário deve ser positivo") BigDecimal unitPrice,
        @Min(value = 1, message = "Quantidade mínima é 1") int quantity,
        @Valid @Size(max = 10, message = "Máximo de 10 modificadores por item") List<OrderItemModifierRequest> modifiers
) {
}
