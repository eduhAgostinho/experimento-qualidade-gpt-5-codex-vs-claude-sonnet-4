package com.example.food_delivery.domain.loyalty;

import com.example.food_delivery.domain.model.CustomerTier;
import java.util.EnumMap;
import java.util.Map;

public class LoyaltyPolicyFactory {

    private final Map<CustomerTier, LoyaltyBenefitPolicy> policies = new EnumMap<>(CustomerTier.class);

    public LoyaltyPolicyFactory() {
        policies.put(CustomerTier.REGULAR, new RegularLoyaltyBenefitPolicy());
        policies.put(CustomerTier.VIP, new VipLoyaltyBenefitPolicy());
        policies.put(CustomerTier.VIP_PLUS, new VipPlusLoyaltyBenefitPolicy());
    }

    public LoyaltyBenefitPolicy getPolicy(CustomerTier tier) {
        return policies.getOrDefault(tier, new RegularLoyaltyBenefitPolicy());
    }
}
