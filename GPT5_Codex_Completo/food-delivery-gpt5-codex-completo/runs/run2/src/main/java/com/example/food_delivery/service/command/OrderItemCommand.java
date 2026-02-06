package com.example.food_delivery.service.command;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemCommand(String itemName,
                               BigDecimal unitPrice,
                               int quantity,
                               List<OrderItemModifierCommand> modifiers) {
}
