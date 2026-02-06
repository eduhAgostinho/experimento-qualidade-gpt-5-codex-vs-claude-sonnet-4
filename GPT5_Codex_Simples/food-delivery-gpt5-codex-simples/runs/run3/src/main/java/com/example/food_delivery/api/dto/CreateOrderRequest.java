package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
        @NotNull(message = "Cliente é obrigatório") Long customerId,
        @NotNull(message = "Tipo de entrega é obrigatório") DeliveryType deliveryType,
        @NotNull(message = "Forma de pagamento é obrigatória") PaymentMethod paymentMethod,
        @NotEmpty(message = "O pedido deve conter itens") @Valid List<OrderItemRequest> items,
        @Min(value = 0, message = "Pontos de fidelidade inválidos") Integer loyaltyPointsToRedeem
) {

    public int loyaltyPointsToRedeemOrZero() {
        return loyaltyPointsToRedeem != null ? loyaltyPointsToRedeem : 0;
    }
}
