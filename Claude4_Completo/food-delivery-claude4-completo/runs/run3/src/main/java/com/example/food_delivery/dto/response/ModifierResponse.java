package com.example.food_delivery.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO de resposta para modificador
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModifierResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal priceChange;
    private Boolean available;
}