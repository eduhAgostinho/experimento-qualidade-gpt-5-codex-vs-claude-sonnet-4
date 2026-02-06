package com.example.food_delivery.service.loyalty;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class VipPlusLoyaltyStrategy implements LoyaltyBenefitStrategy {

    private static final BigDecimal DISCOUNT_RATE = BigDecimal.valueOf(0.10);

    @Override
    public LoyaltyBenefit compute(BigDecimal subtotalAfterPoints) {
        BigDecimal discount = subtotalAfterPoints.multiply(DISCOUNT_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        return new LoyaltyBenefit(discount, true);
    }
}
