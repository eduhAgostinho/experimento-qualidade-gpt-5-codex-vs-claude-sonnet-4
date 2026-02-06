package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer entity representing a customer in the food delivery system
 */
@Entity
@Table(name = "customers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is mandatory")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is mandatory")
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank(message = "Phone is mandatory")
    @Size(min = 10, max = 15, message = "Phone must be between 10 and 15 characters")
    @Column(nullable = false, length = 15)
    private String phone;

    @NotBlank(message = "Address is mandatory")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    @Column(nullable = false)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private LoyaltyTier loyaltyTier = LoyaltyTier.NORMAL;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal loyaltyPoints = BigDecimal.ZERO;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Order> orders = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Adds loyalty points to the customer account
     * @param points Points to add
     */
    public void addLoyaltyPoints(BigDecimal points) {
        if (points != null && points.compareTo(BigDecimal.ZERO) > 0) {
            this.loyaltyPoints = this.loyaltyPoints.add(points);
            updateLoyaltyTier();
        }
    }

    /**
     * Uses loyalty points from customer account
     * @param points Points to use
     * @return true if points were successfully used, false if insufficient points
     */
    public boolean useLoyaltyPoints(BigDecimal points) {
        if (points != null && points.compareTo(BigDecimal.ZERO) > 0 && 
            this.loyaltyPoints.compareTo(points) >= 0) {
            this.loyaltyPoints = this.loyaltyPoints.subtract(points);
            return true;
        }
        return false;
    }

    /**
     * Updates loyalty tier based on total points
     */
    private void updateLoyaltyTier() {
        if (this.loyaltyPoints.compareTo(new BigDecimal("1000")) >= 0) {
            this.loyaltyTier = LoyaltyTier.VIP_PLUS;
        } else if (this.loyaltyPoints.compareTo(new BigDecimal("500")) >= 0) {
            this.loyaltyTier = LoyaltyTier.VIP;
        }
    }

    /**
     * Checks if customer can use express delivery
     * @return true if customer is VIP or VIP+
     */
    public boolean canUseExpressDelivery() {
        return this.loyaltyTier == LoyaltyTier.VIP || this.loyaltyTier == LoyaltyTier.VIP_PLUS;
    }
}