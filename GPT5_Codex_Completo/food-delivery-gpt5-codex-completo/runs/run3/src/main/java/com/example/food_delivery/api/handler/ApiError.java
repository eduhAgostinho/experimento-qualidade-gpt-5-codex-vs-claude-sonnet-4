package com.example.food_delivery.api.handler;

import java.time.OffsetDateTime;
import java.util.List;

public record ApiError(int status, String message, OffsetDateTime timestamp, List<String> errors) {
}
