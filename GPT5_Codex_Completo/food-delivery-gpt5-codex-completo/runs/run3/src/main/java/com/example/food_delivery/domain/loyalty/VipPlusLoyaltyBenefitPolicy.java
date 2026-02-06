package com.example.food_delivery.domain.loyalty;

import com.example.food_delivery.domain.model.Customer;
import java.math.BigDecimal;

class VipPlusLoyaltyBenefitPolicy extends AbstractLoyaltyBenefitPolicy {

    private static final BigDecimal DISCOUNT_RATE = BigDecimal.valueOf(0.10);

    @Override
    protected BigDecimal calculateLoyaltyDiscount(Customer customer, BigDecimal merchandiseTotal) {
        return merchandiseTotal.multiply(DISCOUNT_RATE);
    }

    @Override
    protected BigDecimal calculateDeliveryFee(BigDecimal baseDeliveryFee) {
        return BigDecimal.ZERO;
    }
}
