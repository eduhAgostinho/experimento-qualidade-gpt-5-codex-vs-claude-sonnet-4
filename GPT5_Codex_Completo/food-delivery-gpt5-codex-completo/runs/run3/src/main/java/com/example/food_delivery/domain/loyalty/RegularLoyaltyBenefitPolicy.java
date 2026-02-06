package com.example.food_delivery.domain.loyalty;

import com.example.food_delivery.domain.model.Customer;
import java.math.BigDecimal;

class RegularLoyaltyBenefitPolicy extends AbstractLoyaltyBenefitPolicy {

    @Override
    protected BigDecimal calculateLoyaltyDiscount(Customer customer, BigDecimal merchandiseTotal) {
        return BigDecimal.ZERO;
    }

    @Override
    protected BigDecimal calculateDeliveryFee(BigDecimal baseDeliveryFee) {
        return baseDeliveryFee;
    }
}
