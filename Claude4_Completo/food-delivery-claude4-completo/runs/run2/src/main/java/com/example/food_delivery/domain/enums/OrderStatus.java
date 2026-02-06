package com.example.food_delivery.domain.enums;

/**
 * Enum representing order status
 */
public enum OrderStatus {
    CRIADO("Order created"),
    SAIU_PARA_ENTREGA("Dispatched for delivery"),
    ENTREGUE("Delivered");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}