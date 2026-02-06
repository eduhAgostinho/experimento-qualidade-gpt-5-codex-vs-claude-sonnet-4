package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.domain.enums.PaymentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order entity representing a customer order
 */
@Entity
@Table(name = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    @NotNull(message = "Customer is mandatory")
    private Customer customer;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.CRIADO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private DeliveryType deliveryType = DeliveryType.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @NotNull(message = "Items total is mandatory")
    @PositiveOrZero(message = "Items total must be positive or zero")
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal itemsTotal = BigDecimal.ZERO;

    @NotNull(message = "Delivery fee is mandatory")
    @PositiveOrZero(message = "Delivery fee must be positive or zero")
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal deliveryFee = new BigDecimal("10.00");

    @NotNull(message = "Discount amount is mandatory")
    @PositiveOrZero(message = "Discount amount must be positive or zero")
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull(message = "Loyalty points used is mandatory")
    @PositiveOrZero(message = "Loyalty points used must be positive or zero")
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal loyaltyPointsUsed = BigDecimal.ZERO;

    @NotNull(message = "Total amount is mandatory")
    @PositiveOrZero(message = "Total amount must be positive or zero")
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private LocalDateTime dispatchedAt;

    private LocalDateTime deliveredAt;

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private KitchenJob kitchenJob;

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
     * Calculates the total amount for the order
     * Formula: (itemsTotal - discountAmount - loyaltyPointsUsed) + deliveryFee
     */
    public void calculateTotalAmount() {
        this.itemsTotal = items.stream()
                .map(OrderItem::calculateTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalAmount = itemsTotal
                .subtract(discountAmount)
                .subtract(loyaltyPointsUsed)
                .add(deliveryFee);

        // Ensure total is never negative
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }
    }

    /**
     * Adds an item to the order
     * @param orderItem The item to add
     */
    public void addItem(OrderItem orderItem) {
        if (orderItem != null) {
            items.add(orderItem);
            orderItem.setOrder(this);
            calculateTotalAmount();
        }
    }

    /**
     * Removes an item from the order
     * @param orderItem The item to remove
     */
    public void removeItem(OrderItem orderItem) {
        if (items.remove(orderItem)) {
            orderItem.setOrder(null);
            calculateTotalAmount();
        }
    }

    /**
     * Applies loyalty discount based on customer tier
     */
    public void applyLoyaltyDiscount() {
        if (customer != null && customer.getLoyaltyTier() != null) {
            double discountPercentage = customer.getLoyaltyTier().getDiscountPercentage();
            
            // VIP discount only applies to orders above R$30
            if (discountPercentage > 0 && itemsTotal.compareTo(new BigDecimal("30.00")) > 0) {
                this.discountAmount = itemsTotal.multiply(new BigDecimal(discountPercentage));
            }
            
            // VIP customers get free delivery
            if (customer.getLoyaltyTier().hasFreeDelivery()) {
                this.deliveryFee = BigDecimal.ZERO;
            }
        }
    }

    /**
     * Uses loyalty points as discount
     * @param points Points to use
     * @return true if points were successfully applied
     */
    public boolean useLoyaltyPoints(BigDecimal points) {
        if (customer != null && customer.useLoyaltyPoints(points)) {
            this.loyaltyPointsUsed = points;
            return true;
        }
        return false;
    }

    /**
     * Transitions order to dispatched status
     * @return true if transition was successful
     */
    public boolean dispatch() {
        if (status == OrderStatus.CRIADO && 
            kitchenJob != null && 
            kitchenJob.getStatus() == com.example.food_delivery.domain.enums.KitchenJobStatus.PRONTO) {
            this.status = OrderStatus.SAIU_PARA_ENTREGA;
            this.dispatchedAt = LocalDateTime.now();
            return true;
        }
        return false;
    }

    /**
     * Transitions order to delivered status
     * @return true if transition was successful
     */
    public boolean deliver() {
        if (status == OrderStatus.SAIU_PARA_ENTREGA) {
            this.status = OrderStatus.ENTREGUE;
            this.deliveredAt = LocalDateTime.now();
            
            // Confirm cash payment on delivery
            if (paymentStatus == PaymentStatus.CASH) {
                this.paymentStatus = PaymentStatus.CONFIRMED;
            }
            
            // Award loyalty points (1 point per R$10)
            if (customer != null && totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal pointsToAward = totalAmount.divide(new BigDecimal("10"), 0, BigDecimal.ROUND_DOWN);
                customer.addLoyaltyPoints(pointsToAward);
            }
            
            return true;
        }
        return false;
    }

    /**
     * Checks if order can be dispatched
     * @return true if order can be dispatched
     */
    public boolean canBeDispatched() {
        return status == OrderStatus.CRIADO && 
               kitchenJob != null && 
               kitchenJob.getStatus() == com.example.food_delivery.domain.enums.KitchenJobStatus.PRONTO;
    }

    /**
     * Checks if order can be delivered
     * @return true if order can be delivered
     */
    public boolean canBeDelivered() {
        return status == OrderStatus.SAIU_PARA_ENTREGA;
    }
}