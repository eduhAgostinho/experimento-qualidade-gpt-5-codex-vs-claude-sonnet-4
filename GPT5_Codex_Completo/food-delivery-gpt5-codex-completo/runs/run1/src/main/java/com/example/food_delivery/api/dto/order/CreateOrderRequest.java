package com.example.food_delivery.api.dto.order;

import com.example.food_delivery.domain.order.DeliveryType;
import com.example.food_delivery.domain.order.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
    @NotNull(message = "Customer is required")
    UUID customerId,

    @NotNull(message = "Delivery type is required")
    DeliveryType deliveryType,

    @NotNull(message = "Payment method is required")
    PaymentMethod paymentMethod,

    @NotEmpty(message = "Order must contain items")
    List<@Valid OrderItemRequest> items,

    @Min(value = 0, message = "Points to redeem cannot be negative")
    Integer pointsToRedeem
) {
    public int pointsToRedeemOrZero() {
        return pointsToRedeem == null ? 0 : pointsToRedeem;
    }
}
