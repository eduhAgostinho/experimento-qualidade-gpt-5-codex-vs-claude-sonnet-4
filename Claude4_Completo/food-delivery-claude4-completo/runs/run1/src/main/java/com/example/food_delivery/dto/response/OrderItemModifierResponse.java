package com.example.food_delivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for order item modifier response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemModifierResponse {

    private Long id;
    private String name;
    private BigDecimal additionalPrice;
}