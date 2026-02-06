package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.OrderStatus;
import com.example.food_delivery.domain.model.PaymentMethod;
import com.example.food_delivery.domain.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String code,
        OrderStatus status,
        DeliveryType deliveryType,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal shippingFee,
        BigDecimal totalAmount,
        int loyaltyPointsRedeemed,
        OffsetDateTime createdAt,
        OffsetDateTime dispatchedAt,
        OffsetDateTime deliveredAt,
        KitchenJobResponse kitchenJob,
        CustomerSummaryResponse customer,
        List<OrderItemResponse> items
) {
}
