package com.example.food_delivery.dto.request;

import com.example.food_delivery.enums.DeliveryType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    
    @NotNull(message = "ID do cliente é obrigatório")
    private Long customerId;
    
    @NotEmpty(message = "Lista de itens não pode estar vazia")
    @Valid
    private List<OrderItemRequest> items;
    
    private DeliveryType deliveryType = DeliveryType.NORMAL;
    
    @PositiveOrZero(message = "Pontos de fidelidade devem ser zero ou positivos")
    private Integer loyaltyPointsUsed = 0;
}