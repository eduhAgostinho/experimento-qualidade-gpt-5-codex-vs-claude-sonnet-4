package com.example.food_delivery.api.error;

import java.time.OffsetDateTime;
import java.util.List;

public record ApiError(
    OffsetDateTime timestamp,
    int status,
    String error,
    String message,
    String path,
    List<FieldErrorDetail> fieldErrors
) {
    public record FieldErrorDetail(String field, String message) { }
}
