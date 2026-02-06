package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.KitchenJobStatus;

import java.time.OffsetDateTime;

public record KitchenJobResponse(
        Long id,
        KitchenJobStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime startedAt,
        OffsetDateTime finishedAt
) {
}
