package com.example.food_delivery.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderItemResponse {
    
    private Long id;
    private MenuItemResponse menuItem;
    private List<ItemModifierResponse> modifiers;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String specialInstructions;
}