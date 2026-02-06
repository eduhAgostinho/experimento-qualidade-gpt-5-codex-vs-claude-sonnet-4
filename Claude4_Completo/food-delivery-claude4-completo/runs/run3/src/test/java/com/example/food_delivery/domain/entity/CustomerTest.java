package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Customer Entity Tests")
class CustomerTest {

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("João Silva")
                .email("joao@email.com")
                .loyaltyTier(LoyaltyTier.NORMAL)
                .loyaltyPoints(BigDecimal.ZERO)
                .build();
    }

    @Test
    @DisplayName("Deve adicionar pontos de fidelidade")
    void shouldAddLoyaltyPoints() {
        // Given
        BigDecimal pointsToAdd = new BigDecimal("100");

        // When
        customer.addLoyaltyPoints(pointsToAdd);

        // Then
        assertThat(customer.getLoyaltyPoints()).isEqualByComparingTo(pointsToAdd);
    }

    @Test
    @DisplayName("Não deve adicionar pontos negativos")
    void shouldNotAddNegativePoints() {
        // Given
        BigDecimal initialPoints = customer.getLoyaltyPoints();
        BigDecimal negativePoints = new BigDecimal("-50");

        // When
        customer.addLoyaltyPoints(negativePoints);

        // Then
        assertThat(customer.getLoyaltyPoints()).isEqualByComparingTo(initialPoints);
    }

    @Test
    @DisplayName("Deve atualizar nível de fidelidade para VIP")
    void shouldUpdateLoyaltyTierToVip() {
        // Given
        BigDecimal vipPoints = new BigDecimal("500");

        // When
        customer.addLoyaltyPoints(vipPoints);

        // Then
        assertThat(customer.getLoyaltyTier()).isEqualTo(LoyaltyTier.VIP);
    }

    @Test
    @DisplayName("Deve atualizar nível de fidelidade para VIP+")
    void shouldUpdateLoyaltyTierToVipPlus() {
        // Given
        BigDecimal vipPlusPoints = new BigDecimal("1000");

        // When
        customer.addLoyaltyPoints(vipPlusPoints);

        // Then
        assertThat(customer.getLoyaltyTier()).isEqualTo(LoyaltyTier.VIP_PLUS);
    }

    @Test
    @DisplayName("Deve usar pontos de fidelidade")
    void shouldUseLoyaltyPoints() {
        // Given
        customer.addLoyaltyPoints(new BigDecimal("100"));
        BigDecimal pointsToUse = new BigDecimal("50");

        // When
        BigDecimal usedPoints = customer.useLoyaltyPoints(pointsToUse);

        // Then
        assertThat(usedPoints).isEqualByComparingTo(pointsToUse);
        assertThat(customer.getLoyaltyPoints()).isEqualByComparingTo(new BigDecimal("50"));
    }

    @Test
    @DisplayName("Deve usar todos os pontos disponíveis quando solicitado mais do que possui")
    void shouldUseAllAvailablePointsWhenRequestingMore() {
        // Given
        BigDecimal availablePoints = new BigDecimal("30");
        customer.addLoyaltyPoints(availablePoints);
        BigDecimal pointsToUse = new BigDecimal("50");

        // When
        BigDecimal usedPoints = customer.useLoyaltyPoints(pointsToUse);

        // Then
        assertThat(usedPoints).isEqualByComparingTo(availablePoints);
        assertThat(customer.getLoyaltyPoints()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Cliente VIP pode usar entrega expressa")
    void shouldAllowExpressDeliveryForVipCustomer() {
        // Given
        customer.setLoyaltyTier(LoyaltyTier.VIP);

        // When & Then
        assertThat(customer.canUseExpressDelivery()).isTrue();
    }

    @Test
    @DisplayName("Cliente VIP+ pode usar entrega expressa")
    void shouldAllowExpressDeliveryForVipPlusCustomer() {
        // Given
        customer.setLoyaltyTier(LoyaltyTier.VIP_PLUS);

        // When & Then
        assertThat(customer.canUseExpressDelivery()).isTrue();
    }

    @Test
    @DisplayName("Cliente normal não pode usar entrega expressa")
    void shouldNotAllowExpressDeliveryForNormalCustomer() {
        // Given
        customer.setLoyaltyTier(LoyaltyTier.NORMAL);

        // When & Then
        assertThat(customer.canUseExpressDelivery()).isFalse();
    }
}