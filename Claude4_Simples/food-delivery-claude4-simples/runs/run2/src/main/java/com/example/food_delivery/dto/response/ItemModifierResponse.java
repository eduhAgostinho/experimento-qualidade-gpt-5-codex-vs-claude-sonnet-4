package com.example.food_delivery.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemModifierResponse {
    
    private Long id;
    private String name;
    private String description;
    private BigDecimal priceChange;
    private Boolean available;
}