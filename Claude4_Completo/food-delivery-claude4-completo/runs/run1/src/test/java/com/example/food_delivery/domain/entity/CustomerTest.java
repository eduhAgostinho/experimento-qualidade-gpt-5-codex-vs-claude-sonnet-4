package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class CustomerTest {

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("João Silva")
                .email("joao@test.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .customerType(CustomerType.REGULAR)
                .loyaltyPoints(BigDecimal.ZERO)
                .build();
    }

    @Test
    void addLoyaltyPoints_RegularCustomer_ShouldAddPoints() {
        // Given
        BigDecimal pointsToAdd = BigDecimal.valueOf(50);

        // When
        customer.addLoyaltyPoints(pointsToAdd);

        // Then
        assertThat(customer.getLoyaltyPoints()).isEqualTo(BigDecimal.valueOf(50));
        assertThat(customer.getCustomerType()).isEqualTo(CustomerType.REGULAR);
    }

    @Test
    void addLoyaltyPoints_UpgradeToVIP_ShouldUpdateCustomerType() {
        // Given
        BigDecimal pointsToAdd = BigDecimal.valueOf(150);

        // When
        customer.addLoyaltyPoints(pointsToAdd);

        // Then
        assertThat(customer.getLoyaltyPoints()).isEqualTo(BigDecimal.valueOf(150));
        assertThat(customer.getCustomerType()).isEqualTo(CustomerType.VIP);
    }

    @Test
    void addLoyaltyPoints_UpgradeToVIPPlus_ShouldUpdateCustomerType() {
        // Given
        BigDecimal pointsToAdd = BigDecimal.valueOf(600);

        // When
        customer.addLoyaltyPoints(pointsToAdd);

        // Then
        assertThat(customer.getLoyaltyPoints()).isEqualTo(BigDecimal.valueOf(600));
        assertThat(customer.getCustomerType()).isEqualTo(CustomerType.VIP_PLUS);
    }

    @Test
    void useLoyaltyPoints_SufficientPoints_ShouldReturnTrueAndDeductPoints() {
        // Given
        customer.addLoyaltyPoints(BigDecimal.valueOf(100));
        BigDecimal pointsToUse = BigDecimal.valueOf(50);

        // When
        boolean result = customer.useLoyaltyPoints(pointsToUse);

        // Then
        assertThat(result).isTrue();
        assertThat(customer.getLoyaltyPoints()).isEqualTo(BigDecimal.valueOf(50));
    }

    @Test
    void useLoyaltyPoints_InsufficientPoints_ShouldReturnFalseAndNotDeductPoints() {
        // Given
        customer.addLoyaltyPoints(BigDecimal.valueOf(30));
        BigDecimal pointsToUse = BigDecimal.valueOf(50);

        // When
        boolean result = customer.useLoyaltyPoints(pointsToUse);

        // Then
        assertThat(result).isFalse();
        assertThat(customer.getLoyaltyPoints()).isEqualTo(BigDecimal.valueOf(30));
    }

    @Test
    void getDiscountPercentage_RegularCustomer_ShouldReturnZero() {
        // When
        BigDecimal discount = customer.getDiscountPercentage();

        // Then
        assertThat(discount).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void getDiscountPercentage_VIPCustomer_ShouldReturnFivePercent() {
        // Given
        customer.setCustomerType(CustomerType.VIP);

        // When
        BigDecimal discount = customer.getDiscountPercentage();

        // Then
        assertThat(discount).isEqualTo(BigDecimal.valueOf(0.05));
    }

    @Test
    void getDiscountPercentage_VIPPlusCustomer_ShouldReturnTenPercent() {
        // Given
        customer.setCustomerType(CustomerType.VIP_PLUS);

        // When
        BigDecimal discount = customer.getDiscountPercentage();

        // Then
        assertThat(discount).isEqualTo(BigDecimal.valueOf(0.10));
    }

    @Test
    void hasFreeDelivery_RegularCustomer_ShouldReturnFalse() {
        // When
        boolean hasFreeDelivery = customer.hasFreeDelivery();

        // Then
        assertThat(hasFreeDelivery).isFalse();
    }

    @Test
    void hasFreeDelivery_VIPCustomer_ShouldReturnTrue() {
        // Given
        customer.setCustomerType(CustomerType.VIP);

        // When
        boolean hasFreeDelivery = customer.hasFreeDelivery();

        // Then
        assertThat(hasFreeDelivery).isTrue();
    }

    @Test
    void hasFreeDelivery_VIPPlusCustomer_ShouldReturnTrue() {
        // Given
        customer.setCustomerType(CustomerType.VIP_PLUS);

        // When
        boolean hasFreeDelivery = customer.hasFreeDelivery();

        // Then
        assertThat(hasFreeDelivery).isTrue();
    }

    @Test
    void canUseExpressDelivery_RegularCustomer_ShouldReturnFalse() {
        // When
        boolean canUseExpress = customer.canUseExpressDelivery();

        // Then
        assertThat(canUseExpress).isFalse();
    }

    @Test
    void canUseExpressDelivery_VIPCustomer_ShouldReturnTrue() {
        // Given
        customer.setCustomerType(CustomerType.VIP);

        // When
        boolean canUseExpress = customer.canUseExpressDelivery();

        // Then
        assertThat(canUseExpress).isTrue();
    }

    @Test
    void canUseExpressDelivery_VIPPlusCustomer_ShouldReturnTrue() {
        // Given
        customer.setCustomerType(CustomerType.VIP_PLUS);

        // When
        boolean canUseExpress = customer.canUseExpressDelivery();

        // Then
        assertThat(canUseExpress).isTrue();
    }
}