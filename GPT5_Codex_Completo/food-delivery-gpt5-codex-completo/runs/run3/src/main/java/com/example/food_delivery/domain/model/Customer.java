package com.example.food_delivery.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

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
    private CustomerTier tier = CustomerTier.REGULAR;

    @Column(nullable = false)
    private int loyaltyPoints = 0;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected Customer() {
    }

    public Customer(String name, String email, CustomerTier tier) {
        this.name = name;
        this.email = email;
        if (tier != null) {
            this.tier = tier;
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public CustomerTier getTier() {
        return tier;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void updateProfile(String name, CustomerTier tier) {
        this.name = name;
        if (tier != null) {
            this.tier = tier;
        }
    }

    public void addPoints(int points) {
        this.loyaltyPoints += Math.max(points, 0);
    }

    public void redeemPoints(int points) {
        if (points > loyaltyPoints) {
            throw new IllegalArgumentException("Insufficient loyalty points");
        }
        this.loyaltyPoints -= Math.max(points, 0);
    }
}
