package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.domain.enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order entity representing customer orders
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
    private Customer customer;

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
    private PaymentMethod paymentMethod;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal itemsTotal;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal deliveryFee = BigDecimal.valueOf(10.00);

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column
    private LocalDateTime dispatchedAt;

    @Column
    private LocalDateTime deliveredAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean paymentConfirmed = false;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private KitchenJob kitchenJob;

    /**
     * Calculates the total amount for this order
     */
    public void calculateTotalAmount() {
        this.itemsTotal = items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Apply customer discount if order is above R$30
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (itemsTotal.compareTo(BigDecimal.valueOf(30)) > 0) {
            discountAmount = itemsTotal.multiply(customer.getDiscountPercentage());
        }

        // Apply free delivery for VIP customers
        BigDecimal finalDeliveryFee = customer.hasFreeDelivery() ? BigDecimal.ZERO : this.deliveryFee;

        this.discount = discountAmount;
        this.totalAmount = itemsTotal.subtract(discountAmount).add(finalDeliveryFee);
    }

    /**
     * Adds an item to this order
     * @param orderItem the item to add
     */
    public void addItem(OrderItem orderItem) {
        orderItem.setOrder(this);
        this.items.add(orderItem);
        calculateTotalAmount();
    }

    /**
     * Marks order as dispatched
     */
    public void dispatch() {
        if (this.status != OrderStatus.CRIADO) {
            throw new IllegalStateException("Only orders with status CRIADO can be dispatched");
        }
        if (this.kitchenJob == null || !this.kitchenJob.isReady()) {
            throw new IllegalStateException("Order cannot be dispatched until kitchen job is ready");
        }
        this.status = OrderStatus.SAIU_PARA_ENTREGA;
        this.dispatchedAt = LocalDateTime.now();
    }

    /**
     * Marks order as delivered and confirms payment if cash
     */
    public void deliver() {
        if (this.status != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new IllegalStateException("Only dispatched orders can be delivered");
        }
        this.status = OrderStatus.ENTREGUE;
        this.deliveredAt = LocalDateTime.now();

        // Confirm payment for cash orders
        if (this.paymentMethod == PaymentMethod.CASH) {
            this.paymentConfirmed = true;
        }

        // Award loyalty points (1 point per R$10)
        BigDecimal points = totalAmount.divide(BigDecimal.valueOf(10), 0, BigDecimal.ROUND_DOWN);
        customer.addLoyaltyPoints(points);
    }

    /**
     * Validates if express delivery can be used
     */
    public void validateExpressDelivery() {
        if (this.deliveryType == DeliveryType.EXPRESS && !customer.canUseExpressDelivery()) {
            throw new IllegalArgumentException("Express delivery is only available for VIP and VIP+ customers");
        }
    }
}