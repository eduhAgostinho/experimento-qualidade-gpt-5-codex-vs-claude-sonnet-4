package com.example.food_delivery.dto.response;

import com.example.food_delivery.domain.enums.KitchenJobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for kitchen job response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenJobResponse {
    private Long id;
    private Long orderId;
    private KitchenJobStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private Long preparationTimeInMinutes;
}