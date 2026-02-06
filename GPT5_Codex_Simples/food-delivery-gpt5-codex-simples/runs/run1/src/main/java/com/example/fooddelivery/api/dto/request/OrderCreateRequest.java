package com.example.fooddelivery.api.dto.request;

import com.example.fooddelivery.domain.model.enumtype.DeliveryType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OrderCreateRequest(
        @NotNull(message = "Cliente é obrigatório") Long customerId,
        @NotNull(message = "Tipo de entrega é obrigatório") DeliveryType deliveryType,
        @NotEmpty(message = "Pedido deve conter ao menos um item") @Valid List<OrderItemRequest> items,
        @Min(value = 0, message = "Pontos de fidelidade utilizados não podem ser negativos") Integer loyaltyPointsToRedeem
) {
}
