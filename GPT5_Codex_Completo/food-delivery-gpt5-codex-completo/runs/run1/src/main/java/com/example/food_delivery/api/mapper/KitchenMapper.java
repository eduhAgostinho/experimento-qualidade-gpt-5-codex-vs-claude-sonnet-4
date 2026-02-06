package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.kitchen.KitchenJobResponse;
import com.example.food_delivery.domain.kitchen.KitchenJob;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class KitchenMapper {

    public KitchenJobResponse toResponse(KitchenJob job) {
        return new KitchenJobResponse(
            job.getId(),
            job.getOrder().getId(),
            job.getStatus(),
            job.getCreatedAt(),
            job.getStartedAt(),
            job.getFinishedAt()
        );
    }

    public List<KitchenJobResponse> toResponse(List<KitchenJob> jobs) {
        return jobs.stream()
            .map(this::toResponse)
            .toList();
    }
}
