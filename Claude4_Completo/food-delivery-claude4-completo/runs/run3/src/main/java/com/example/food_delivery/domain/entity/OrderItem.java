package com.example.food_delivery.domain.entity;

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
 * Entidade representando um item do pedido
 */
@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "special_instructions", length = 500)
    private String specialInstructions;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "order_item_modifiers",
        joinColumns = @JoinColumn(name = "order_item_id"),
        inverseJoinColumns = @JoinColumn(name = "modifier_id")
    )
    @Builder.Default
    private List<Modifier> appliedModifiers = new ArrayList<>();

    /**
     * Calcula o preço total do item considerando modificadores
     */
    public void calculateTotalPrice() {
        BigDecimal modifiersPrice = appliedModifiers.stream()
                .map(Modifier::getPriceChange)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal itemPrice = unitPrice.add(modifiersPrice);
        this.totalPrice = itemPrice.multiply(new BigDecimal(quantity));
    }

    /**
     * Adiciona um modificador ao item
     */
    public void addModifier(Modifier modifier) {
        if (modifier != null && modifier.isAvailable()) {
            appliedModifiers.add(modifier);
            calculateTotalPrice();
        }
    }

    /**
     * Remove um modificador do item
     */
    public void removeModifier(Modifier modifier) {
        appliedModifiers.remove(modifier);
        calculateTotalPrice();
    }

    /**
     * Atualiza a quantidade e recalcula o preço
     */
    public void updateQuantity(Integer newQuantity) {
        if (newQuantity != null && newQuantity > 0) {
            this.quantity = newQuantity;
            calculateTotalPrice();
        }
    }
}