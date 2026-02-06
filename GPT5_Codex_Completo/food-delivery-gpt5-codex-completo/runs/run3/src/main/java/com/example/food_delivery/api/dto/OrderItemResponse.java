package com.example.food_delivery.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemResponse(Long id,
                                String name,
                                BigDecimal unitPrice,
                                int quantity,
                                BigDecimal modifiersTotal,
                                BigDecimal totalValue,
                                List<OrderItemModifierResponse> modifiers) {
}
