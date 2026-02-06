package com.example.food_delivery.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal unitPrice;
    private Integer quantity;
    private String modifiers;
    private BigDecimal modifiersPrice;
    private BigDecimal totalPrice;
}