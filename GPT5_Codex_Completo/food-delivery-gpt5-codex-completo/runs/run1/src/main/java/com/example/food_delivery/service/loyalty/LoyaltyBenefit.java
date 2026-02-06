package com.example.food_delivery.service.loyalty;

import java.math.BigDecimal;

public record LoyaltyBenefit(BigDecimal subtotalDiscount,
                             BigDecimal deliveryFee,
                             int pointsToRedeem,
                             BigDecimal pointsDiscount) {

    public static LoyaltyBenefit of(BigDecimal subtotalDiscount,
                                    BigDecimal deliveryFee,
                                    int pointsToRedeem,
                                    BigDecimal pointsDiscount) {
        return new LoyaltyBenefit(subtotalDiscount, deliveryFee, pointsToRedeem, pointsDiscount);
    }
}
