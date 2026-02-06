package com.example.food_delivery.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderItem entity representing an item within an order
 */
@Entity
@Table(name = "order_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "menu_item_id", nullable = false)
    @NotNull(message = "Menu item is mandatory")
    private MenuItem menuItem;

    @NotNull(message = "Quantity is mandatory")
    @Positive(message = "Quantity must be positive")
    @Column(nullable = false)
    private Integer quantity;

    @NotNull(message = "Unit price is mandatory")
    @Positive(message = "Unit price must be positive")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "order_item_modifiers",
        joinColumns = @JoinColumn(name = "order_item_id"),
        inverseJoinColumns = @JoinColumn(name = "modifier_id")
    )
    @Builder.Default
    private List<Modifier> modifiers = new ArrayList<>();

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
     * Calculates the total price for this order item including modifiers
     * @return Total price (unit price + modifiers) * quantity
     */
    public BigDecimal calculateTotalPrice() {
        BigDecimal itemPrice = unitPrice;
        
        // Add modifier prices
        BigDecimal modifierPrice = modifiers.stream()
                .map(Modifier::getPriceChange)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalUnitPrice = itemPrice.add(modifierPrice);
        return totalUnitPrice.multiply(new BigDecimal(quantity));
    }

    /**
     * Adds a modifier to this order item
     * @param modifier The modifier to add
     */
    public void addModifier(Modifier modifier) {
        if (modifier != null && !modifiers.contains(modifier)) {
            modifiers.add(modifier);
        }
    }

    /**
     * Removes a modifier from this order item
     * @param modifier The modifier to remove
     */
    public void removeModifier(Modifier modifier) {
        modifiers.remove(modifier);
    }
}