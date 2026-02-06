package com.example.food_delivery.api.dto.response;

import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.OrderStatus;
import com.example.food_delivery.domain.model.PaymentStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        OrderStatus status,
        DeliveryType deliveryType,
        PaymentStatus paymentStatus,
        BigDecimal subtotal,
        BigDecimal modifiersTotal,
        BigDecimal deliveryFee,
        BigDecimal discountTotal,
        BigDecimal total,
        int pointsUsed,
        int pointsEarned,
        CustomerSummaryResponse customer,
        List<OrderItemResponse> items,
        KitchenJobResponse kitchenJob,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
