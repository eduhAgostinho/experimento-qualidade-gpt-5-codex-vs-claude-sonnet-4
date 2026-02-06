package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.CustomerType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer entity representing restaurant customers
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

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(nullable = false, length = 200)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CustomerType customerType = CustomerType.REGULAR;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal loyaltyPoints = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Order> orders = new ArrayList<>();

    /**
     * Adds loyalty points to customer account
     * @param points points to add
     */
    public void addLoyaltyPoints(BigDecimal points) {
        this.loyaltyPoints = this.loyaltyPoints.add(points);
        updateCustomerType();
    }

    /**
     * Uses loyalty points as discount
     * @param points points to use
     * @return true if points were successfully used
     */
    public boolean useLoyaltyPoints(BigDecimal points) {
        if (this.loyaltyPoints.compareTo(points) >= 0) {
            this.loyaltyPoints = this.loyaltyPoints.subtract(points);
            return true;
        }
        return false;
    }

    /**
     * Updates customer type based on loyalty points
     */
    private void updateCustomerType() {
        if (loyaltyPoints.compareTo(BigDecimal.valueOf(500)) >= 0) {
            this.customerType = CustomerType.VIP_PLUS;
        } else if (loyaltyPoints.compareTo(BigDecimal.valueOf(100)) >= 0) {
            this.customerType = CustomerType.VIP;
        }
    }

    /**
     * Calculates discount percentage based on customer type
     * @return discount percentage as BigDecimal
     */
    public BigDecimal getDiscountPercentage() {
        return switch (customerType) {
            case VIP -> BigDecimal.valueOf(0.05); // 5%
            case VIP_PLUS -> BigDecimal.valueOf(0.10); // 10%
            default -> BigDecimal.ZERO;
        };
    }

    /**
     * Checks if customer has free delivery
     * @return true if customer has free delivery
     */
    public boolean hasFreeDelivery() {
        return customerType == CustomerType.VIP || customerType == CustomerType.VIP_PLUS;
    }

    /**
     * Checks if customer can use express delivery
     * @return true if customer can use express delivery
     */
    public boolean canUseExpressDelivery() {
        return customerType == CustomerType.VIP || customerType == CustomerType.VIP_PLUS;
    }
}