package com.example.food_delivery.service.loyalty;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.food_delivery.domain.customer.LoyaltyTier;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LoyaltyBenefitServiceTest {

    @Autowired
    private LoyaltyBenefitService loyaltyBenefitService;

    @Test
    void standardTierShouldKeepDeliveryFeeAndNoDiscount() {
        LoyaltyBenefit benefit = loyaltyBenefitService.evaluate(
            LoyaltyTier.STANDARD,
            new BigDecimal("25.00"),
            5,
            3
        );

        assertThat(benefit.deliveryFee()).isEqualByComparingTo("10.00");
        assertThat(benefit.subtotalDiscount()).isEqualByComparingTo("0.00");
        assertThat(benefit.pointsToRedeem()).isEqualTo(3);
    }

    @Test
    void vipTierShouldApplyDiscountOnlyAboveThreshold() {
        LoyaltyBenefit benefitBelow = loyaltyBenefitService.evaluate(
            LoyaltyTier.VIP,
            new BigDecimal("20.00"),
            10,
            10
        );
        assertThat(benefitBelow.subtotalDiscount()).isEqualByComparingTo("0.00");

        LoyaltyBenefit benefitAbove = loyaltyBenefitService.evaluate(
            LoyaltyTier.VIP,
            new BigDecimal("40.00"),
            10,
            10
        );
        assertThat(benefitAbove.subtotalDiscount()).isEqualByComparingTo("2.00");
        assertThat(benefitAbove.deliveryFee()).isEqualByComparingTo("0.00");
    }

    @Test
    void vipPlusShouldApplyTenPercentDiscount() {
        LoyaltyBenefit benefit = loyaltyBenefitService.evaluate(
            LoyaltyTier.VIP_PLUS,
            new BigDecimal("50.00"),
            0,
            0
        );

        assertThat(benefit.subtotalDiscount()).isEqualByComparingTo("5.00");
        assertThat(benefit.deliveryFee()).isEqualByComparingTo("0.00");
    }
}
