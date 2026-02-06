package com.example.food_delivery.entity;

import com.example.food_delivery.enums.CustomerTier;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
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
    private CustomerTier tier = CustomerTier.REGULAR;
    
    @Column(nullable = false)
    private Integer loyaltyPoints = 0;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders;
    
    public void addLoyaltyPoints(Integer points) {
        this.loyaltyPoints += points;
    }
    
    public void deductLoyaltyPoints(Integer points) {
        this.loyaltyPoints = Math.max(0, this.loyaltyPoints - points);
    }
    
    public BigDecimal getDiscountPercentage() {
        return switch (tier) {
            case VIP -> new BigDecimal("0.05");
            case VIP_PLUS -> new BigDecimal("0.10");
            default -> BigDecimal.ZERO;
        };
    }
    
    public boolean isFreeShipping() {
        return tier == CustomerTier.VIP || tier == CustomerTier.VIP_PLUS;
    }
}