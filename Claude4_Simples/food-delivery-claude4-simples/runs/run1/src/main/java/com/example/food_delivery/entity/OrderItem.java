package com.example.food_delivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(nullable = false)
    private String itemName;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;
    
    @Column(nullable = false)
    private Integer quantity = 1;
    
    @OneToMany(mappedBy = "orderItem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ItemModifier> modifiers;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal itemTotal = BigDecimal.ZERO;
    
    public BigDecimal calculateItemTotal() {
        BigDecimal modifiersTotal = modifiers.stream()
                .map(ItemModifier::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return basePrice.add(modifiersTotal).multiply(new BigDecimal(quantity));
    }
    
    public void updateItemTotal() {
        this.itemTotal = calculateItemTotal();
    }
}