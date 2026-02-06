package com.example.food_delivery.domain.loyalty;

import com.example.food_delivery.domain.model.Customer;
import java.math.BigDecimal;

class VipLoyaltyBenefitPolicy extends AbstractLoyaltyBenefitPolicy {

    private static final BigDecimal THRESHOLD = BigDecimal.valueOf(30);
    private static final BigDecimal DISCOUNT_RATE = BigDecimal.valueOf(0.05);

    @Override
    protected BigDecimal calculateLoyaltyDiscount(Customer customer, BigDecimal merchandiseTotal) {
        if (merchandiseTotal.compareTo(THRESHOLD) >= 0) {
            return merchandiseTotal.multiply(DISCOUNT_RATE);
        }
        return BigDecimal.ZERO;
    }

    @Override
    protected BigDecimal calculateDeliveryFee(BigDecimal baseDeliveryFee) {
        return BigDecimal.ZERO;
    }
}
