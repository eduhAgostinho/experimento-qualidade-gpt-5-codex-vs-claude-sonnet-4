package com.example.food_delivery.service.loyalty;

import java.math.BigDecimal;
import java.math.RoundingMode;

abstract class AbstractLoyaltyBenefitCalculator implements LoyaltyBenefitCalculator {

    protected static final BigDecimal TEN = BigDecimal.TEN;

    protected int resolvePointsToRedeem(BigDecimal subtotalAfterDiscount,
                                        BigDecimal deliveryFee,
                                        int availablePoints,
                                        int requestedPoints) {
        if (requestedPoints <= 0 || availablePoints <= 0) {
            return 0;
        }
        int cappedByAvailability = Math.min(requestedPoints, availablePoints);
    BigDecimal total = subtotalAfterDiscount.add(deliveryFee);
    BigDecimal maxRedeemable = total.setScale(0, RoundingMode.FLOOR);
        return Math.min(cappedByAvailability, maxRedeemable.intValue());
    }

    protected LoyaltyBenefit composeBenefit(BigDecimal subtotalDiscount,
                                            BigDecimal deliveryFee,
                                            int pointsRedeemed) {
        BigDecimal pointsDiscount = BigDecimal.valueOf(pointsRedeemed);
        return LoyaltyBenefit.of(subtotalDiscount, deliveryFee, pointsRedeemed, pointsDiscount);
    }
}
