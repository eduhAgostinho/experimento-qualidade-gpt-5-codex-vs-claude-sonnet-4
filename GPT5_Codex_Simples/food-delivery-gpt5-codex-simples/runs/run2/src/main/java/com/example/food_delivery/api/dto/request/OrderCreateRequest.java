package com.example.food_delivery.api.dto.request;

import com.example.food_delivery.domain.model.DeliveryType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;

public record OrderCreateRequest(
        @NotNull(message = "Cliente é obrigatório") Long customerId,
        @NotNull(message = "Tipo de entrega é obrigatório") DeliveryType deliveryType,
        @NotEmpty(message = "Pedido deve conter itens") List<@Valid OrderItemRequest> items,
        @PositiveOrZero(message = "Pontos devem ser positivos") Integer pointsToUse
) {
}
