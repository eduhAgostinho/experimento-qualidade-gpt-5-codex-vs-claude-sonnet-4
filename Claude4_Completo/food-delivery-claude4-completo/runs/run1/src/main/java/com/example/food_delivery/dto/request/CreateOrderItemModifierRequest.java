package com.example.food_delivery.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for creating an order item modifier
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderItemModifierRequest {

    @NotBlank(message = "Modifier name is required")
    @Size(max = 100, message = "Modifier name must not exceed 100 characters")
    private String name;

    @NotNull(message = "Additional price is required")
    @DecimalMin(value = "0.0", message = "Additional price must be non-negative")
    private BigDecimal additionalPrice;
}