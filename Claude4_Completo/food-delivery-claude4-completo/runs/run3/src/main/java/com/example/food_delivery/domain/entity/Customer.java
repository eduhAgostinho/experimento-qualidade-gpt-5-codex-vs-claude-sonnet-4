package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade representando um cliente
 */
@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(nullable = false)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "loyalty_tier", nullable = false)
    @Builder.Default
    private LoyaltyTier loyaltyTier = LoyaltyTier.NORMAL;

    @Column(name = "loyalty_points", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal loyaltyPoints = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Order> orders = new ArrayList<>();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Adiciona pontos de fidelidade
     */
    public void addLoyaltyPoints(BigDecimal points) {
        if (points != null && points.compareTo(BigDecimal.ZERO) > 0) {
            this.loyaltyPoints = this.loyaltyPoints.add(points);
            updateLoyaltyTier();
        }
    }

    /**
     * Usa pontos de fidelidade (retorna o valor usado)
     */
    public BigDecimal useLoyaltyPoints(BigDecimal pointsToUse) {
        if (pointsToUse == null || pointsToUse.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal availablePoints = this.loyaltyPoints;
        BigDecimal usedPoints = pointsToUse.compareTo(availablePoints) <= 0 ? 
            pointsToUse : availablePoints;

        this.loyaltyPoints = this.loyaltyPoints.subtract(usedPoints);
        return usedPoints;
    }

    /**
     * Atualiza o nível de fidelidade baseado nos pontos
     */
    private void updateLoyaltyTier() {
        if (loyaltyPoints.compareTo(new BigDecimal("1000")) >= 0) {
            this.loyaltyTier = LoyaltyTier.VIP_PLUS;
        } else if (loyaltyPoints.compareTo(new BigDecimal("500")) >= 0) {
            this.loyaltyTier = LoyaltyTier.VIP;
        }
    }

    /**
     * Verifica se pode usar entrega expressa
     */
    public boolean canUseExpressDelivery() {
        return loyaltyTier == LoyaltyTier.VIP || loyaltyTier == LoyaltyTier.VIP_PLUS;
    }
}