package com.example.food_delivery.api.dto.response;

import com.example.food_delivery.domain.model.KitchenStatus;
import java.time.OffsetDateTime;

public record KitchenJobResponse(
        Long id,
        Long orderId,
        KitchenStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime startedAt,
        OffsetDateTime finishedAt
) {
}
