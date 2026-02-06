package com.example.food_delivery.domain.enums;

/**
 * Enum representing delivery types
 */
public enum DeliveryType {
    NORMAL("Normal delivery"),
    EXPRESS("Express delivery - VIP customers only");

    private final String description;

    DeliveryType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}