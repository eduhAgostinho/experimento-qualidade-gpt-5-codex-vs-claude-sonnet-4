package com.example.food_delivery.service.loyalty;

import java.math.BigDecimal;

public record LoyaltyBenefit(BigDecimal discountAmount, boolean freeShipping) {

    public static LoyaltyBenefit none() {
        return new LoyaltyBenefit(BigDecimal.ZERO, false);
    }
}
