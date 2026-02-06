package com.example.food_delivery.dto.response;

import com.example.food_delivery.enums.KitchenJobStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KitchenJobResponse {
    
    private Long id;
    private Long orderId;
    private KitchenJobStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}