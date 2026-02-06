package com.example.food_delivery.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_items")
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "order_item_modifiers",
        joinColumns = @JoinColumn(name = "order_item_id"),
        inverseJoinColumns = @JoinColumn(name = "modifier_id")
    )
    private List<ItemModifier> modifiers;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    @Column(length = 500)
    private String specialInstructions;
    
    public BigDecimal calculateTotalPrice() {
        BigDecimal modifiersTotal = modifiers != null ? 
            modifiers.stream()
                .map(ItemModifier::getPriceChange)
                .reduce(BigDecimal.ZERO, BigDecimal::add) 
            : BigDecimal.ZERO;
            
        BigDecimal itemTotal = unitPrice.add(modifiersTotal);
        return itemTotal.multiply(new BigDecimal(quantity));
    }
}