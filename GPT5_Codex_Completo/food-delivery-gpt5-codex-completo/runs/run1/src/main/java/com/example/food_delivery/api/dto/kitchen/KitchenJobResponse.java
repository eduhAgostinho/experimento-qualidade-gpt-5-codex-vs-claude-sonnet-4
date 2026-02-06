package com.example.food_delivery.api.dto.kitchen;

import com.example.food_delivery.domain.kitchen.KitchenJobStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record KitchenJobResponse(
    UUID id,
    UUID orderId,
    KitchenJobStatus status,
    OffsetDateTime createdAt,
    OffsetDateTime startedAt,
    OffsetDateTime finishedAt
) {
}
