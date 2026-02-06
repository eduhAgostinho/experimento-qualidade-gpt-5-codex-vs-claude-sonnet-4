package com.example.food_delivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
    
    private Long id;
    private String itemName;
    private BigDecimal basePrice;
    private Integer quantity;
    private List<ItemModifierResponse> modifiers;
    private BigDecimal itemTotal;
}