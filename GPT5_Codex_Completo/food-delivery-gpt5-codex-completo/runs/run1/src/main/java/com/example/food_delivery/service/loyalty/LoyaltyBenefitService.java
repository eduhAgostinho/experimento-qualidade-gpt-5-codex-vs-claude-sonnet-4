package com.example.food_delivery.service.loyalty;

import com.example.food_delivery.domain.customer.LoyaltyTier;
import com.example.food_delivery.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LoyaltyBenefitService {

    private static final BigDecimal BASE_DELIVERY_FEE = new BigDecimal("10.00");
    private final Map<LoyaltyTier, LoyaltyBenefitCalculator> calculators;

    public LoyaltyBenefitService(List<LoyaltyBenefitCalculator> calculators) {
        this.calculators = calculators.stream()
            .collect(() -> new EnumMap<>(LoyaltyTier.class),
                (map, calc) -> map.put(calc.supportsTier(), calc),
                Map::putAll);
    }

    public LoyaltyBenefit evaluate(LoyaltyTier tier,
                                   BigDecimal subtotal,
                                   int availablePoints,
                                   int requestedPoints) {
        LoyaltyBenefitCalculator calculator = calculators.get(tier);
        if (calculator == null) {
            throw new BusinessException("No loyalty calculator registered for tier " + tier);
        }
        BigDecimal baseDelivery = tier.hasFreeShipping() ? BigDecimal.ZERO : BASE_DELIVERY_FEE;
        boolean qualifiesForThreshold = subtotal.compareTo(new BigDecimal("30.00")) >= 0;
        return calculator.calculate(subtotal, baseDelivery, availablePoints, requestedPoints, qualifiesForThreshold);
    }
}
