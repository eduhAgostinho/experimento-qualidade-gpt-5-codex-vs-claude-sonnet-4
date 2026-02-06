package com.example.food_delivery.service.loyalty;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

@Component
public class LoyaltyBenefitResolver {

    private final Map<LoyaltyTier, LoyaltyBenefitStrategy> strategies = new EnumMap<>(LoyaltyTier.class);

    public LoyaltyBenefitResolver(RegularLoyaltyStrategy regular,
                                  VipLoyaltyStrategy vip,
                                  VipPlusLoyaltyStrategy vipPlus) {
        strategies.put(LoyaltyTier.REGULAR, regular);
        strategies.put(LoyaltyTier.VIP, vip);
        strategies.put(LoyaltyTier.VIP_PLUS, vipPlus);
    }

    public LoyaltyBenefit resolve(LoyaltyTier tier, java.math.BigDecimal subtotalAfterPoints) {
        LoyaltyBenefitStrategy strategy = strategies.getOrDefault(tier, strategies.get(LoyaltyTier.REGULAR));
        return strategy.compute(subtotalAfterPoints);
    }
}
