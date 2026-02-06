package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerId,
        String customerName,
        OrderStatus status,
        DeliveryType deliveryType,
        BigDecimal subtotal,
        BigDecimal shippingFee,
        BigDecimal loyaltyDiscount,
        BigDecimal total,
        int pointsRedeemed,
        int pointsEarned,
        OffsetDateTime createdAt,
        OffsetDateTime dispatchedAt,
        OffsetDateTime deliveredAt,
        List<OrderItemResponse> items,
        PaymentResponse payment,
        KitchenJobResponse kitchenJob
) {
}
