package com.example.food_delivery.domain.enums;

/**
 * Enum representing payment status
 */
public enum PaymentStatus {
    PENDING("Payment pending"),
    CONFIRMED("Payment confirmed"),
    CASH("Cash payment - confirmed on delivery");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}