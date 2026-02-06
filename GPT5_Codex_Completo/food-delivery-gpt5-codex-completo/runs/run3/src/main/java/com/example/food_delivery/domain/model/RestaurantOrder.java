package com.example.food_delivery.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "orders")
public class RestaurantOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "customer_id", nullable = false)
    @jakarta.persistence.ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CRIADO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryType deliveryType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(nullable = false)
    private BigDecimal itemsTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal modifiersTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal loyaltyDiscountValue = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal pointsDiscountValue = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal totalValue = BigDecimal.ZERO;

    @Column(nullable = false)
    private int loyaltyPointsUsed;

    @Column(nullable = false)
    private int loyaltyPointsEarned;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(nullable = false)
    private OffsetDateTime lastStatusChangeAt = OffsetDateTime.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private KitchenJob kitchenJob;

    protected RestaurantOrder() {
    }

    public RestaurantOrder(Customer customer, DeliveryType deliveryType, PaymentMethod paymentMethod) {
        this.customer = customer;
        this.deliveryType = deliveryType;
        this.paymentMethod = paymentMethod;
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public DeliveryType getDeliveryType() {
        return deliveryType;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public BigDecimal getItemsTotal() {
        return itemsTotal;
    }

    public BigDecimal getModifiersTotal() {
        return modifiersTotal;
    }

    public BigDecimal getLoyaltyDiscountValue() {
        return loyaltyDiscountValue;
    }

    public BigDecimal getPointsDiscountValue() {
        return pointsDiscountValue;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public BigDecimal getTotalDiscountValue() {
        return loyaltyDiscountValue.add(pointsDiscountValue);
    }

    public int getLoyaltyPointsUsed() {
        return loyaltyPointsUsed;
    }

    public int getLoyaltyPointsEarned() {
        return loyaltyPointsEarned;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getLastStatusChangeAt() {
        return lastStatusChangeAt;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public KitchenJob getKitchenJob() {
        return kitchenJob;
    }

    public void setPricing(BigDecimal itemsTotal,
                           BigDecimal modifiersTotal,
                           BigDecimal loyaltyDiscountValue,
                           BigDecimal pointsDiscountValue,
                           BigDecimal deliveryFee,
                           BigDecimal totalValue,
                           int loyaltyPointsUsed,
                           int loyaltyPointsEarned) {
        this.itemsTotal = itemsTotal;
        this.modifiersTotal = modifiersTotal;
        this.loyaltyDiscountValue = loyaltyDiscountValue;
        this.pointsDiscountValue = pointsDiscountValue;
        this.deliveryFee = deliveryFee;
        this.totalValue = totalValue;
        this.loyaltyPointsUsed = loyaltyPointsUsed;
        this.loyaltyPointsEarned = loyaltyPointsEarned;
    }

    public void setItems(List<OrderItem> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
        }
    }

    public void setKitchenJob(KitchenJob kitchenJob) {
        this.kitchenJob = kitchenJob;
    }

    public void markDispatched() {
        this.status = OrderStatus.SAIU_PARA_ENTREGA;
        this.lastStatusChangeAt = OffsetDateTime.now();
    }

    public void markDelivered() {
        this.status = OrderStatus.ENTREGUE;
        this.paymentStatus = PaymentStatus.CONFIRMED;
        this.lastStatusChangeAt = OffsetDateTime.now();
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
