package com.example.fooddelivery.api.dto.response;

import com.example.fooddelivery.domain.model.enumtype.KitchenJobStatus;

public record KitchenJobResponse(
        Long id,
        KitchenJobStatus status
) {
}
