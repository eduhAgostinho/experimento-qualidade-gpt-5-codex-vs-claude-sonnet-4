package com.example.food_delivery.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemModifierRequest {
    
    private String name;
    private BigDecimal price = BigDecimal.ZERO;
}