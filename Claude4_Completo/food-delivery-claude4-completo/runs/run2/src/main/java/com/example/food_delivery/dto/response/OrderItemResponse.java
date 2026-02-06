package com.example.food_delivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for order item response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
    private Long id;
    private String menuItemName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private List<ModifierResponse> modifiers;
    private BigDecimal totalPrice;
}