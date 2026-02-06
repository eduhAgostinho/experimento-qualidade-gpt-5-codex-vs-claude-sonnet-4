package com.example.food_delivery.domain.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "order_item_modifiers")
public class OrderItemModifier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id")
    private OrderItem orderItem;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceImpact;

    protected OrderItemModifier() {
        // JPA only
    }

    public OrderItemModifier(String name, BigDecimal priceImpact) {
        this.name = name;
        this.priceImpact = priceImpact;
    }

    public Long getId() {
        return id;
    }

    public OrderItem getOrderItem() {
        return orderItem;
    }

    void assignItem(OrderItem orderItem) {
        this.orderItem = orderItem;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPriceImpact() {
        return priceImpact;
    }
}
