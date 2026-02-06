package com.example.food_delivery.api.dto.order;

import com.example.food_delivery.domain.kitchen.KitchenJobStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record KitchenJobSummary(
    UUID id,
    KitchenJobStatus status,
    OffsetDateTime createdAt,
    OffsetDateTime startedAt,
    OffsetDateTime finishedAt
) {
}
