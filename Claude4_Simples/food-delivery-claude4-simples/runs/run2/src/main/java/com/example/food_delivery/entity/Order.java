package com.example.food_delivery.entity;

import com.example.food_delivery.enums.DeliveryType;
import com.example.food_delivery.enums.OrderStatus;
import com.example.food_delivery.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> items;
    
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
    private BigDecimal shippingFee = BigDecimal.ZERO;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pointsUsed = BigDecimal.ZERO;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    private LocalDateTime dispatchedAt;
    
    private LocalDateTime deliveredAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void dispatch() {
        if (status != OrderStatus.CRIADO) {
            throw new IllegalStateException("Apenas pedidos com status CRIADO podem sair para entrega");
        }
        status = OrderStatus.SAIU_PARA_ENTREGA;
        dispatchedAt = LocalDateTime.now();
    }
    
    public void deliver() {
        if (status != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new IllegalStateException("Apenas pedidos que saíram para entrega podem ser marcados como entregues");
        }
        status = OrderStatus.ENTREGUE;
        paymentStatus = PaymentStatus.CONFIRMED;
        deliveredAt = LocalDateTime.now();
    }
    
    public BigDecimal calculateLoyaltyPoints() {
        return total.divide(new BigDecimal("10"), 0, RoundingMode.DOWN);
    }
}