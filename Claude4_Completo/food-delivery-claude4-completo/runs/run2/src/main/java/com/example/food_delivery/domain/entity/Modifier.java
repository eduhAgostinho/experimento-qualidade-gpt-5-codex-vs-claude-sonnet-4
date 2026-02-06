package com.example.food_delivery.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Modifier entity representing modifications to menu items
 */
@Entity
@Table(name = "modifiers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Modifier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is mandatory")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    @Column(length = 255)
    private String description;

    @NotNull(message = "Price change is mandatory")
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal priceChange = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Boolean available = true;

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
     * Checks if this modifier increases the price
     * @return true if priceChange is positive
     */
    public boolean increasesPrice() {
        return priceChange.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Checks if this modifier decreases the price
     * @return true if priceChange is negative
     */
    public boolean decreasesPrice() {
        return priceChange.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Checks if this modifier doesn't change the price
     * @return true if priceChange is zero
     */
    public boolean isNeutral() {
        return priceChange.compareTo(BigDecimal.ZERO) == 0;
    }
}