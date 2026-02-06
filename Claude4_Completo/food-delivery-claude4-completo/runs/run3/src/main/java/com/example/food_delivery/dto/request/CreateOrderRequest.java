package com.example.food_delivery.dto.request;

import com.example.food_delivery.domain.enums.DeliveryType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO para criação de pedido
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotNull(message = "ID do cliente é obrigatório")
    private Long customerId;

    @NotNull(message = "Tipo de entrega é obrigatório")
    private DeliveryType deliveryType;

    private String deliveryAddress;

    @NotEmpty(message = "Lista de itens não pode estar vazia")
    @Valid
    private List<OrderItemRequest> items;

    @DecimalMin(value = "0.0", inclusive = true, message = "Pontos de fidelidade devem ser não-negativos")
    private BigDecimal loyaltyPointsToUse;
}