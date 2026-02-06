package com.example.food_delivery.service.dto;

import java.math.BigDecimal;

public record OrderItemModifierCommand(String name, BigDecimal priceAdjustment) {
}
