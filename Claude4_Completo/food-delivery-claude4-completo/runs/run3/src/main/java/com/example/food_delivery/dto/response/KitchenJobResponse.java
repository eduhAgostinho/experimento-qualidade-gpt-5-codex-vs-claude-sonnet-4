package com.example.food_delivery.dto.response;

import com.example.food_delivery.domain.enums.KitchenJobStatus;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de resposta para tarefa da cozinha
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenJobResponse {

    private Long id;
    private Long orderId;
    private KitchenJobStatus status;
    private Integer estimatedPreparationTimeMinutes;
    private Integer priorityLevel;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
}