package com.example.food_delivery.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.util.Objects;

@Embeddable
public class OrderItemModifier {

    @Column(name = "modifier_name", nullable = false)
    private String name;

    @Column(name = "price_adjustment", nullable = false)
    private BigDecimal priceAdjustment = BigDecimal.ZERO;

    protected OrderItemModifier() {
    }

    public OrderItemModifier(String name, BigDecimal priceAdjustment) {
        this.name = Objects.requireNonNull(name, "Modifier name is required");
        this.priceAdjustment = priceAdjustment == null ? BigDecimal.ZERO : priceAdjustment;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPriceAdjustment() {
        return priceAdjustment;
    }
}
