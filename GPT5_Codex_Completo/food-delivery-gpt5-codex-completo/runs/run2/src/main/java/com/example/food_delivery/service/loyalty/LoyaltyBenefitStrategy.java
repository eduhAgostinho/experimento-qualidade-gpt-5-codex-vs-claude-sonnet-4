package com.example.food_delivery.service.loyalty;

import java.math.BigDecimal;

public interface LoyaltyBenefitStrategy {

    LoyaltyBenefit compute(BigDecimal subtotalAfterPoints);
}
