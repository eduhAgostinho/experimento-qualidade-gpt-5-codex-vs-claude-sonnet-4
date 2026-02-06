package com.example.food_delivery.entity;

import com.example.food_delivery.enums.CustomerType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor 
@AllArgsConstructor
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
    
    @Column(nullable = false)
    private String phone;
    
    @Column(nullable = false)
    private String address;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomerType customerType = CustomerType.REGULAR;
    
    @Column(nullable = false, precision = 10, scale = 0)
    private BigDecimal loyaltyPoints = BigDecimal.ZERO;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public boolean isVip() {
        return customerType == CustomerType.VIP || customerType == CustomerType.VIP_PLUS;
    }
    
    public boolean canUseExpress() {
        return customerType == CustomerType.VIP || customerType == CustomerType.VIP_PLUS;
    }
    
    public BigDecimal getDiscountPercentage() {
        return switch (customerType) {
            case VIP -> new BigDecimal("0.05");
            case VIP_PLUS -> new BigDecimal("0.10");
            default -> BigDecimal.ZERO;
        };
    }
    
    public boolean hasFreeShipping() {
        return customerType == CustomerType.VIP || customerType == CustomerType.VIP_PLUS;
    }
}