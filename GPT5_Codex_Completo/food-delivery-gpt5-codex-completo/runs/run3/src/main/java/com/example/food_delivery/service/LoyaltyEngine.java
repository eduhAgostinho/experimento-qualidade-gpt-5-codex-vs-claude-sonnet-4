package com.example.food_delivery.service;

import com.example.food_delivery.domain.loyalty.LoyaltyBenefits;
import com.example.food_delivery.domain.loyalty.LoyaltyPolicyFactory;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerTier;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class LoyaltyEngine {

    private static final BigDecimal DEFAULT_DELIVERY_FEE = BigDecimal.TEN;

    private final LoyaltyPolicyFactory policyFactory = new LoyaltyPolicyFactory();

    public LoyaltyBenefits calculate(Customer customer,
                                     BigDecimal itemsTotal,
                                     BigDecimal modifiersTotal,
                                     int pointsToRedeem) {
        CustomerTier tier = customer.getTier();
        return policyFactory.getPolicy(tier)
                .calculate(customer, itemsTotal, modifiersTotal, DEFAULT_DELIVERY_FEE, pointsToRedeem);
    }

    public BigDecimal getBaseDeliveryFee() {
        return DEFAULT_DELIVERY_FEE;
    }
}
