package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.enums.PaymentMethod;
import com.example.food_delivery.domain.enums.PaymentStatus;

import java.math.BigDecimal;

public record PaymentResponse(
        Long id,
        PaymentMethod method,
        PaymentStatus status,
        BigDecimal amount
) {
}
