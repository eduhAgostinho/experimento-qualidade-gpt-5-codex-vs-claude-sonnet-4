package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.response.KitchenJobResponse;
import com.example.food_delivery.domain.model.KitchenJob;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class KitchenJobMapper {

    public KitchenJobResponse toResponse(KitchenJob job) {
        if (job == null) {
            return null;
        }
        return new KitchenJobResponse(
                job.getId(),
                job.getOrder() != null ? job.getOrder().getId() : null,
                job.getStatus(),
                job.getCreatedAt(),
                job.getStartedAt(),
                job.getFinishedAt()
        );
    }

    public List<KitchenJobResponse> toResponseList(List<KitchenJob> jobs) {
        return jobs.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
