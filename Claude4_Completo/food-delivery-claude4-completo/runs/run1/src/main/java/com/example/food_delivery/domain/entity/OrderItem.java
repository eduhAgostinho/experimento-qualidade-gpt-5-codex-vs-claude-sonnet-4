package com.example.food_delivery.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Order item entity representing items within an order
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

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @OneToMany(mappedBy = "orderItem", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    private List<OrderItemModifier> modifiers = new ArrayList<>();

    /**
     * Calculates the total price for this order item including modifiers
     * @return total price as BigDecimal
     */
    public BigDecimal getTotalPrice() {
        BigDecimal modifiersTotal = modifiers.stream()
                .map(OrderItemModifier::getAdditionalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return unitPrice.add(modifiersTotal).multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Adds a modifier to this order item
     * @param modifier the modifier to add
     */
    public void addModifier(OrderItemModifier modifier) {
        modifier.setOrderItem(this);
        this.modifiers.add(modifier);
    }
}