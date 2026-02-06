package com.example.food_delivery.service.loyalty;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class RegularLoyaltyStrategy implements LoyaltyBenefitStrategy {

    @Override
    public LoyaltyBenefit compute(BigDecimal subtotalAfterPoints) {
        return LoyaltyBenefit.none();
    }
}
