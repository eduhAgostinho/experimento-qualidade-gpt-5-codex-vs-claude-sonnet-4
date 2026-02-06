package com.example.fooddelivery.api.dto.response;

import com.example.fooddelivery.domain.model.enumtype.DeliveryType;
import com.example.fooddelivery.domain.model.enumtype.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        OrderStatus status,
        DeliveryType deliveryType,
        CustomerSummaryResponse customer,
        BigDecimal subtotal,
        BigDecimal modifiersTotal,
        BigDecimal shippingFee,
        BigDecimal discount,
        BigDecimal total,
        int loyaltyPointsUsed,
        int loyaltyPointsEarned,
        List<OrderItemResponse> items,
        PaymentResponse payment,
        KitchenJobResponse kitchenJob,
        Instant createdAt
) {
}
