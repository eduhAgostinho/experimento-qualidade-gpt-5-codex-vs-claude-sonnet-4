package com.example.food_delivery.service.loyalty;

import com.example.food_delivery.domain.customer.LoyaltyTier;
import java.math.BigDecimal;

public interface LoyaltyBenefitCalculator {

    LoyaltyTier supportsTier();

    LoyaltyBenefit calculate(BigDecimal subtotal,
                             BigDecimal baseDeliveryFee,
                             int availablePoints,
                             int requestedPoints,
                             boolean qualifiesForVipDiscountThreshold);
}
