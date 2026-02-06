package com.example.food_delivery.api.dto;

import java.math.BigDecimal;

public record OrderPricingResponse(BigDecimal itemsTotal,
                                   BigDecimal modifiersTotal,
                                   BigDecimal loyaltyDiscountValue,
                                   BigDecimal pointsDiscountValue,
                                   BigDecimal deliveryFee,
                                   BigDecimal totalValue,
                                   int loyaltyPointsUsed,
                                   int loyaltyPointsEarned) {
}
