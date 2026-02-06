package com.example.food_delivery.entity;

import com.example.food_delivery.enums.DeliveryType;
import com.example.food_delivery.enums.OrderStatus;
import com.example.food_delivery.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> items;
    
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private KitchenJob kitchenJob;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CRIADO;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryType deliveryType = DeliveryType.NORMAL;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal shippingFee = new BigDecimal("10.00");
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;
    
    @Column
    private Integer loyaltyPointsUsed = 0;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column
    private LocalDateTime dispatchedAt;
    
    @Column
    private LocalDateTime deliveredAt;
    
    public BigDecimal calculateSubtotal() {
        return items.stream()
                .map(OrderItem::getItemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public void calculateTotal() {
        this.subtotal = calculateSubtotal();
        
        // Apply customer discount
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (customer != null && subtotal.compareTo(new BigDecimal("30.00")) >= 0) {
            discountAmount = subtotal.multiply(customer.getDiscountPercentage());
        }
        this.discount = discountAmount;
        
        // Apply shipping fee
        BigDecimal finalShippingFee = BigDecimal.ZERO;
        if (customer == null || !customer.isFreeShipping()) {
            finalShippingFee = this.shippingFee;
        }
        
        this.total = subtotal.subtract(discountAmount).add(finalShippingFee);
    }
    
    public boolean canDispatch() {
        return status == OrderStatus.CRIADO && 
               kitchenJob != null && 
               kitchenJob.getStatus() == com.example.food_delivery.enums.KitchenJobStatus.PRONTO;
    }
    
    public boolean canDeliver() {
        return status == OrderStatus.SAIU_PARA_ENTREGA;
    }
}