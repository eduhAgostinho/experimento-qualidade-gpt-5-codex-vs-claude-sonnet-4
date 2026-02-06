package com.example.food_delivery.service.loyalty;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class VipLoyaltyStrategy implements LoyaltyBenefitStrategy {

    private static final BigDecimal DISCOUNT_RATE = BigDecimal.valueOf(0.05);
    private static final BigDecimal THRESHOLD = BigDecimal.valueOf(30);

    @Override
    public LoyaltyBenefit compute(BigDecimal subtotalAfterPoints) {
        if (subtotalAfterPoints.compareTo(THRESHOLD) < 0) {
            return new LoyaltyBenefit(BigDecimal.ZERO, true);
        }
        BigDecimal discount = subtotalAfterPoints.multiply(DISCOUNT_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        return new LoyaltyBenefit(discount, true);
    }
}
