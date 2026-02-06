package com.example.food_delivery.api.dto.order;

import com.example.food_delivery.domain.order.DeliveryType;
import com.example.food_delivery.domain.order.OrderStatus;
import com.example.food_delivery.domain.order.PaymentMethod;
import com.example.food_delivery.domain.order.PaymentStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID id,
    UUID customerId,
    OrderStatus status,
    DeliveryType deliveryType,
    PaymentMethod paymentMethod,
    PaymentStatus paymentStatus,
    BigDecimal subtotal,
    BigDecimal discount,
    BigDecimal deliveryFee,
    BigDecimal total,
    int pointsUsed,
    int pointsEarned,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt,
    List<OrderItemResponse> items,
    KitchenJobSummary kitchenJob
) {
}
