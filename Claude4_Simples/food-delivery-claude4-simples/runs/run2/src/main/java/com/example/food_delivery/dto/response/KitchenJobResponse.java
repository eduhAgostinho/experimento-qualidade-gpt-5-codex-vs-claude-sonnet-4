package com.example.food_delivery.dto.response;

import com.example.food_delivery.enums.KitchenJobStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class KitchenJobResponse {
    
    private Long id;
    private Long orderId;
    private KitchenJobStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private String notes;
}