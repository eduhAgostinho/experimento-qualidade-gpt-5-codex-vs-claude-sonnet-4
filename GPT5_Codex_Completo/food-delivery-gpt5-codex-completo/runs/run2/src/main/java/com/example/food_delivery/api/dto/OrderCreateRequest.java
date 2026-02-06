package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OrderCreateRequest(
        @NotNull(message = "Cliente é obrigatório") Long customerId,
        @NotNull(message = "Tipo de entrega é obrigatório") DeliveryType deliveryType,
        @NotNull(message = "Forma de pagamento é obrigatória") PaymentMethod paymentMethod,
        @Min(value = 0, message = "Pontos para resgate não podem ser negativos") int pointsToRedeem,
        @NotEmpty(message = "Lista de itens não pode ser vazia") List<@Valid OrderItemRequest> items
) {
}
