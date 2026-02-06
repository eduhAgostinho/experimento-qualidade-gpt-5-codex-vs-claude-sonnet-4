package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.OrderStatus;
import com.example.food_delivery.domain.model.PaymentStatus;

import java.time.OffsetDateTime;

public record OrderDispatchResponse(
        Long id,
        OrderStatus status,
        PaymentStatus paymentStatus,
        OffsetDateTime dispatchedAt
) {
}
