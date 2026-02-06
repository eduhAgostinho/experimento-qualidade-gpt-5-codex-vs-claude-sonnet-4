package com.example.food_delivery.service.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemCommand(String name,
                               BigDecimal unitPrice,
                               int quantity,
                               List<OrderItemModifierCommand> modifiers) {
}
