package com.example.food_delivery.domain.enums;

/**
 * Enum representing customer loyalty tiers
 */
public enum LoyaltyTier {
    NORMAL(0.0, false, "Normal customer"),
    VIP(0.05, true, "VIP customer - 5% discount on orders above R$30 + free delivery"),
    VIP_PLUS(0.10, true, "VIP+ customer - 10% discount + free delivery");

    private final double discountPercentage;
    private final boolean freeDelivery;
    private final String description;

    LoyaltyTier(double discountPercentage, boolean freeDelivery, String description) {
        this.discountPercentage = discountPercentage;
        this.freeDelivery = freeDelivery;
        this.description = description;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public boolean hasFreeDelivery() {
        return freeDelivery;
    }

    public String getDescription() {
        return description;
    }
}