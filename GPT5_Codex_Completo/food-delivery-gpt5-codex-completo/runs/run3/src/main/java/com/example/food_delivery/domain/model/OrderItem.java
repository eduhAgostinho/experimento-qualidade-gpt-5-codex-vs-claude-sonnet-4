package com.example.food_delivery.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.CollectionTable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private RestaurantOrder order;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    @ElementCollection
    @CollectionTable(name = "order_item_modifiers", joinColumns = @JoinColumn(name = "order_item_id"))
    private List<OrderItemModifier> modifiers = new ArrayList<>();

    @Column(nullable = false)
    private BigDecimal modifiersTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal totalValue = BigDecimal.ZERO;

    protected OrderItem() {
    }

    public OrderItem(RestaurantOrder order, String name, BigDecimal unitPrice, int quantity) {
        this.order = order;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public RestaurantOrder getOrder() {
        return order;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public List<OrderItemModifier> getModifiers() {
        return Collections.unmodifiableList(modifiers);
    }

    public BigDecimal getModifiersTotal() {
        return modifiersTotal;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setModifiers(List<OrderItemModifier> modifiers) {
        this.modifiers.clear();
        if (modifiers != null) {
            this.modifiers.addAll(modifiers);
        }
    }

    public void updateTotals(BigDecimal modifiersTotal, BigDecimal totalValue) {
        this.modifiersTotal = modifiersTotal;
        this.totalValue = totalValue;
    }
}
