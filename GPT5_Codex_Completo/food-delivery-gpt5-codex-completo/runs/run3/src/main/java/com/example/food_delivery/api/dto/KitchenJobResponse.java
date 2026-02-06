package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.KitchenJobStatus;
import java.time.OffsetDateTime;

public record KitchenJobResponse(Long id,
                                 Long orderId,
                                 KitchenJobStatus status,
                                 OffsetDateTime createdAt,
                                 OffsetDateTime startedAt,
                                 OffsetDateTime finishedAt) {
}
