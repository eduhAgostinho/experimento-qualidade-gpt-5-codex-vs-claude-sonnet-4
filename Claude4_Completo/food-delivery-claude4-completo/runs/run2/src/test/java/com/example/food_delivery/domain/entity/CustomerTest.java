package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Customer entity
 */
class CustomerTest {

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("João Silva")
                .email("joao.silva@email.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .loyaltyTier(LoyaltyTier.NORMAL)
                .loyaltyPoints(BigDecimal.ZERO)
                .build();
    }

    @Test
    void addLoyaltyPoints_Success() {
        // Given
        BigDecimal pointsToAdd = new BigDecimal("100");
        BigDecimal initialPoints = customer.getLoyaltyPoints();

        // When
        customer.addLoyaltyPoints(pointsToAdd);

        // Then
        assertEquals(initialPoints.add(pointsToAdd), customer.getLoyaltyPoints());
    }

    @Test
    void addLoyaltyPoints_UpdatesTierToVip() {
        // Given
        BigDecimal pointsToAdd = new BigDecimal("600");

        // When
        customer.addLoyaltyPoints(pointsToAdd);

        // Then
        assertEquals(LoyaltyTier.VIP, customer.getLoyaltyTier());
        assertEquals(pointsToAdd, customer.getLoyaltyPoints());
    }

    @Test
    void addLoyaltyPoints_UpdatesTierToVipPlus() {
        // Given
        BigDecimal pointsToAdd = new BigDecimal("1200");

        // When
        customer.addLoyaltyPoints(pointsToAdd);

        // Then
        assertEquals(LoyaltyTier.VIP_PLUS, customer.getLoyaltyTier());
        assertEquals(pointsToAdd, customer.getLoyaltyPoints());
    }

    @Test
    void addLoyaltyPoints_NullPoints_DoesNothing() {
        // Given
        BigDecimal initialPoints = customer.getLoyaltyPoints();
        LoyaltyTier initialTier = customer.getLoyaltyTier();

        // When
        customer.addLoyaltyPoints(null);

        // Then
        assertEquals(initialPoints, customer.getLoyaltyPoints());
        assertEquals(initialTier, customer.getLoyaltyTier());
    }

    @Test
    void addLoyaltyPoints_NegativePoints_DoesNothing() {
        // Given
        BigDecimal initialPoints = customer.getLoyaltyPoints();
        LoyaltyTier initialTier = customer.getLoyaltyTier();

        // When
        customer.addLoyaltyPoints(new BigDecimal("-50"));

        // Then
        assertEquals(initialPoints, customer.getLoyaltyPoints());
        assertEquals(initialTier, customer.getLoyaltyTier());
    }

    @Test
    void useLoyaltyPoints_Success() {
        // Given
        customer.setLoyaltyPoints(new BigDecimal("100"));
        BigDecimal pointsToUse = new BigDecimal("50");

        // When
        boolean result = customer.useLoyaltyPoints(pointsToUse);

        // Then
        assertTrue(result);
        assertEquals(new BigDecimal("50"), customer.getLoyaltyPoints());
    }

    @Test
    void useLoyaltyPoints_InsufficientPoints_ReturnsFalse() {
        // Given
        customer.setLoyaltyPoints(new BigDecimal("30"));
        BigDecimal pointsToUse = new BigDecimal("50");

        // When
        boolean result = customer.useLoyaltyPoints(pointsToUse);

        // Then
        assertFalse(result);
        assertEquals(new BigDecimal("30"), customer.getLoyaltyPoints());
    }

    @Test
    void useLoyaltyPoints_NullPoints_ReturnsFalse() {
        // Given
        customer.setLoyaltyPoints(new BigDecimal("100"));
        BigDecimal initialPoints = customer.getLoyaltyPoints();

        // When
        boolean result = customer.useLoyaltyPoints(null);

        // Then
        assertFalse(result);
        assertEquals(initialPoints, customer.getLoyaltyPoints());
    }

    @Test
    void canUseExpressDelivery_NormalCustomer_ReturnsFalse() {
        // Given
        customer.setLoyaltyTier(LoyaltyTier.NORMAL);

        // When
        boolean result = customer.canUseExpressDelivery();

        // Then
        assertFalse(result);
    }

    @Test
    void canUseExpressDelivery_VipCustomer_ReturnsTrue() {
        // Given
        customer.setLoyaltyTier(LoyaltyTier.VIP);

        // When
        boolean result = customer.canUseExpressDelivery();

        // Then
        assertTrue(result);
    }

    @Test
    void canUseExpressDelivery_VipPlusCustomer_ReturnsTrue() {
        // Given
        customer.setLoyaltyTier(LoyaltyTier.VIP_PLUS);

        // When
        boolean result = customer.canUseExpressDelivery();

        // Then
        assertTrue(result);
    }
}