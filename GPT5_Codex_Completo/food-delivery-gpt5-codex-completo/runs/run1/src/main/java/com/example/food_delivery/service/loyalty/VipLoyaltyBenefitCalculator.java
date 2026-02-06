package com.example.food_delivery.service.loyalty;

import com.example.food_delivery.domain.customer.LoyaltyTier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
class VipLoyaltyBenefitCalculator extends AbstractLoyaltyBenefitCalculator {

    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.05");

    @Override
    public LoyaltyTier supportsTier() {
        return LoyaltyTier.VIP;
    }

    @Override
    public LoyaltyBenefit calculate(BigDecimal subtotal,
                                    BigDecimal baseDeliveryFee,
                                    int availablePoints,
                                    int requestedPoints,
                                    boolean qualifiesForVipDiscountThreshold) {
        BigDecimal discount = qualifiesForVipDiscountThreshold
            ? subtotal.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
        BigDecimal subtotalAfterDiscount = subtotal.subtract(discount);
        int pointsRedeemed = resolvePointsToRedeem(subtotalAfterDiscount, BigDecimal.ZERO, availablePoints, requestedPoints);
        return composeBenefit(discount, BigDecimal.ZERO, pointsRedeemed);
    }
}
