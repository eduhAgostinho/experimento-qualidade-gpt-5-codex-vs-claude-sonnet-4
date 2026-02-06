package com.example.food_delivery.service.loyalty;

import com.example.food_delivery.domain.customer.LoyaltyTier;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
class StandardLoyaltyBenefitCalculator extends AbstractLoyaltyBenefitCalculator {

    @Override
    public LoyaltyTier supportsTier() {
        return LoyaltyTier.STANDARD;
    }

    @Override
    public LoyaltyBenefit calculate(BigDecimal subtotal,
                                    BigDecimal baseDeliveryFee,
                                    int availablePoints,
                                    int requestedPoints,
                                    boolean qualifiesForVipDiscountThreshold) {
        int pointsRedeemed = resolvePointsToRedeem(subtotal, baseDeliveryFee, availablePoints, requestedPoints);
        return composeBenefit(BigDecimal.ZERO, baseDeliveryFee, pointsRedeemed);
    }
}
