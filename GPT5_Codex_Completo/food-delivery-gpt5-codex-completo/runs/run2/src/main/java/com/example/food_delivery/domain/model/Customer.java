package com.example.food_delivery.domain.model;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private LoyaltyTier loyaltyTier = LoyaltyTier.REGULAR;

    @Builder.Default
    @Column(nullable = false)
    private int loyaltyPoints = 0;

    @Builder.Default
    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Version
    private Long version;

    public void addPoints(int points) {
        if (points <= 0) {
            return;
        }
        this.loyaltyPoints += points;
    }

    public void redeemPoints(int points) {
        if (points <= 0) {
            return;
        }
        if (points > loyaltyPoints) {
            throw new IllegalArgumentException("Insufficient loyalty points");
        }
        this.loyaltyPoints -= points;
    }

    public boolean isVip() {
        return loyaltyTier == LoyaltyTier.VIP || loyaltyTier == LoyaltyTier.VIP_PLUS;
    }

    public boolean isVipPlus() {
        return loyaltyTier == LoyaltyTier.VIP_PLUS;
    }
}
