package com.example.food_delivery.api.dto;

import java.util.List;

public record KitchenJobListResponse(
        List<KitchenJobResponse> jobs
) {
}
