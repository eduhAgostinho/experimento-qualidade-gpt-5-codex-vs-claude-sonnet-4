package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.OrderStatus;
import com.example.food_delivery.domain.model.PaymentMethod;
import com.example.food_delivery.domain.model.PaymentStatus;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(Long id,
                            OrderStatus status,
                            DeliveryType deliveryType,
                            PaymentMethod paymentMethod,
                            PaymentStatus paymentStatus,
                            CustomerSummaryResponse customer,
                            OrderPricingResponse pricing,
                            List<OrderItemResponse> items,
                            KitchenJobResponse kitchenJob,
                            OffsetDateTime createdAt,
                            OffsetDateTime lastStatusChangeAt) {
}
