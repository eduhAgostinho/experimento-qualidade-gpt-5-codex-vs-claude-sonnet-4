package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.KitchenJobResponse;
import com.example.food_delivery.domain.model.KitchenJob;
import org.springframework.stereotype.Component;

@Component
public class KitchenJobMapper {

    public KitchenJobResponse toResponse(KitchenJob job) {
        return new KitchenJobResponse(job.getId(),
                job.getOrder().getId(),
                job.getStatus(),
                job.getCreatedAt(),
                job.getStartedAt(),
                job.getFinishedAt());
    }
}
