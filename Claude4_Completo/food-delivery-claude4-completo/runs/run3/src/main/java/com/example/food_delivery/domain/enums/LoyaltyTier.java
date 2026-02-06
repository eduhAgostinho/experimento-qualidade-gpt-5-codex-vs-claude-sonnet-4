package com.example.food_delivery.domain.enums;

import java.math.BigDecimal;

/**
 * Níveis de fidelidade do cliente
 */
public enum LoyaltyTier {
    NORMAL(BigDecimal.ZERO, false),
    VIP(new BigDecimal("0.05"), true),
    VIP_PLUS(new BigDecimal("0.10"), true);

    private final BigDecimal discount;
    private final boolean freeShipping;

    LoyaltyTier(BigDecimal discount, boolean freeShipping) {
        this.discount = discount;
        this.freeShipping = freeShipping;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public boolean hasFreeShipping() {
        return freeShipping;
    }

    /**
     * Verifica se o desconto se aplica com base no valor mínimo
     */
    public boolean isDiscountApplicable(BigDecimal orderValue) {
        if (this == NORMAL) {
            return false;
        }
        return orderValue.compareTo(new BigDecimal("30.00")) >= 0;
    }
}