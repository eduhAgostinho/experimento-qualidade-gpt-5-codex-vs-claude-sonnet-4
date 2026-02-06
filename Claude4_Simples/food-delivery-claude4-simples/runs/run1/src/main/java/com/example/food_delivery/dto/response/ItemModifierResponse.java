package com.example.food_delivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemModifierResponse {
    
    private Long id;
    private String name;
    private BigDecimal price;
}