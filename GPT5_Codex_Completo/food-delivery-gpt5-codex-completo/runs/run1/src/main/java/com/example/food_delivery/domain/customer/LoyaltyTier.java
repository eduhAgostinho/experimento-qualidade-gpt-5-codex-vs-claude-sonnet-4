package com.example.food_delivery.domain.customer;

public enum LoyaltyTier {
    STANDARD,
    VIP,
    VIP_PLUS;

    public boolean allowsExpressDelivery() {
        return this != STANDARD;
    }

    public boolean hasFreeShipping() {
        return this != STANDARD;
    }

    public double discountRate() {
        return switch (this) {
            case STANDARD -> 0.0;
            case VIP -> 0.05;
            case VIP_PLUS -> 0.10;
        };
    }
}
