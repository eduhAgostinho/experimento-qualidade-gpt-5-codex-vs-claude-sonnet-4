package com.example.food_delivery.domain.loyalty;

import com.example.food_delivery.domain.model.Customer;
import java.math.BigDecimal;

public interface LoyaltyBenefitPolicy {

    LoyaltyBenefits calculate(Customer customer,
                              BigDecimal itemsTotal,
                              BigDecimal modifiersTotal,
                              BigDecimal baseDeliveryFee,
                              int pointsToRedeem);
}
