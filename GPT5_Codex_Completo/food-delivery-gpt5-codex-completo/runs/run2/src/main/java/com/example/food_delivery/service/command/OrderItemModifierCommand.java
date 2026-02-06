package com.example.food_delivery.service.command;

import java.math.BigDecimal;

public record OrderItemModifierCommand(String description, BigDecimal priceDelta) {
}
