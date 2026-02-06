package com.example.fooddelivery.api.dto.response;

import com.example.fooddelivery.domain.model.enumtype.PaymentMethod;
import com.example.fooddelivery.domain.model.enumtype.PaymentStatus;
import java.math.BigDecimal;

public record PaymentResponse(
        Long id,
        PaymentMethod method,
        PaymentStatus status,
        BigDecimal amount
) {
}
