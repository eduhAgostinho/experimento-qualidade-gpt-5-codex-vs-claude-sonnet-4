package com.example.food_delivery.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItemResponse {
    
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private Boolean available;
}