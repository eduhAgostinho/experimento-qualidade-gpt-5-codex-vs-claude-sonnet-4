package com.example.food_delivery.domain.loyalty;

import java.math.BigDecimal;

public record LoyaltyBenefits(BigDecimal loyaltyDiscountValue,
                              BigDecimal pointsDiscountValue,
                              BigDecimal deliveryFee,
                              int pointsRedeemed,
                              int pointsEarned) {

    public BigDecimal totalDiscount() {
        return loyaltyDiscountValue.add(pointsDiscountValue);
    }
}
