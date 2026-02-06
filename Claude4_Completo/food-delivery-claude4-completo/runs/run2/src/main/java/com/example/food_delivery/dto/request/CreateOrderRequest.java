package com.example.food_delivery.dto.request;

import com.example.food_delivery.domain.enums.DeliveryType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for creating a new order
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotNull(message = "Customer ID is mandatory")
    private Long customerId;

    @NotEmpty(message = "Order must have at least one item")
    @Valid
    private List<OrderItemRequest> items;

    @NotNull(message = "Delivery type is mandatory")
    private DeliveryType deliveryType;

    @PositiveOrZero(message = "Loyalty points to use must be positive or zero")
    @Builder.Default
    private BigDecimal loyaltyPointsToUse = BigDecimal.ZERO;
}