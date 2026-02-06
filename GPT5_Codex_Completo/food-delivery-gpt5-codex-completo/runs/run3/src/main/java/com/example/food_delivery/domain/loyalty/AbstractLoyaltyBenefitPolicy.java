package com.example.food_delivery.domain.loyalty;

import com.example.food_delivery.domain.model.Customer;
import java.math.BigDecimal;

abstract class AbstractLoyaltyBenefitPolicy implements LoyaltyBenefitPolicy {

    private static final BigDecimal TEN = BigDecimal.TEN;

    @Override
    public LoyaltyBenefits calculate(Customer customer,
                                     BigDecimal itemsTotal,
                                     BigDecimal modifiersTotal,
                                     BigDecimal baseDeliveryFee,
                                     int pointsToRedeem) {
        BigDecimal merchandiseTotal = itemsTotal.add(modifiersTotal);
        BigDecimal loyaltyDiscount = calculateLoyaltyDiscount(customer, merchandiseTotal);
        BigDecimal deliveryFee = calculateDeliveryFee(baseDeliveryFee);

    BigDecimal amountBeforePoints = merchandiseTotal
                .add(deliveryFee)
                .subtract(loyaltyDiscount)
                .max(BigDecimal.ZERO);

        int sanitizedPointsToRedeem = Math.max(pointsToRedeem, 0);
        int pointsRedeemed = Math.min(sanitizedPointsToRedeem, amountBeforePoints.intValue());
        BigDecimal pointsDiscount = BigDecimal.valueOf(pointsRedeemed);

        BigDecimal amountAfterPoints = amountBeforePoints.subtract(pointsDiscount).max(BigDecimal.ZERO);
        int pointsEarned = amountAfterPoints.divideToIntegralValue(TEN).intValue();

    return new LoyaltyBenefits(loyaltyDiscount, pointsDiscount, deliveryFee, pointsRedeemed, pointsEarned);
    }

    protected abstract BigDecimal calculateLoyaltyDiscount(Customer customer, BigDecimal merchandiseTotal);

    protected abstract BigDecimal calculateDeliveryFee(BigDecimal baseDeliveryFee);
}
