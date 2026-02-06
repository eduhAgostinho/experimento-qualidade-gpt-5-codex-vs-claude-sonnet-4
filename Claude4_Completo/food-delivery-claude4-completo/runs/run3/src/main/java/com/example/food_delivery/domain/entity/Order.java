package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.domain.enums.PaymentType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade representando um pedido
 */
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.CRIADO;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", nullable = false)
    @Builder.Default
    private DeliveryType deliveryType = DeliveryType.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false)
    @Builder.Default
    private PaymentType paymentType = PaymentType.PENDING;

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "shipping_fee", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal shippingFee = new BigDecimal("10.00");

    @Column(name = "discount_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "loyalty_points_used", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal loyaltyPointsUsed = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "delivery_address", nullable = false)
    private String deliveryAddress;

    @Column(name = "estimated_delivery_time")
    private LocalDateTime estimatedDeliveryTime;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "dispatched_at")
    private LocalDateTime dispatchedAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private KitchenJob kitchenJob;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Calcula o subtotal dos itens
     */
    public void calculateSubtotal() {
        this.subtotal = items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calcula o valor total do pedido
     */
    public void calculateTotalAmount() {
        calculateSubtotal();
        this.totalAmount = subtotal
                .add(shippingFee)
                .subtract(discountAmount)
                .subtract(loyaltyPointsUsed);
        
        // Garante que o total não seja negativo
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }
    }

    /**
     * Muda o status do pedido para SAIU_PARA_ENTREGA
     */
    public void dispatch() {
        if (status != OrderStatus.CRIADO) {
            throw new IllegalStateException("Pedido só pode ser despachado se estiver com status CRIADO");
        }
        
        if (kitchenJob == null || kitchenJob.getStatus() != com.example.food_delivery.domain.enums.KitchenJobStatus.PRONTO) {
            throw new IllegalStateException("Pedido só pode ser despachado quando a tarefa da cozinha estiver PRONTO");
        }
        
        this.status = OrderStatus.SAIU_PARA_ENTREGA;
        this.dispatchedAt = LocalDateTime.now();
    }

    /**
     * Muda o status do pedido para ENTREGUE
     */
    public void deliver() {
        if (status != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new IllegalStateException("Pedido só pode ser entregue se estiver com status SAIU_PARA_ENTREGA");
        }
        
        this.status = OrderStatus.ENTREGUE;
        this.deliveredAt = LocalDateTime.now();
        
        // Confirma pagamento CASH automaticamente
        if (paymentType == PaymentType.PENDING) {
            this.paymentType = PaymentType.CASH;
        }
    }

    /**
     * Calcula pontos de fidelidade gerados (1 ponto a cada R$10)
     */
    public BigDecimal calculateLoyaltyPointsEarned() {
        if (status != OrderStatus.ENTREGUE) {
            return BigDecimal.ZERO;
        }
        
        return totalAmount.divide(new BigDecimal("10"), 0, java.math.RoundingMode.DOWN);
    }

    /**
     * Verifica se o pedido pode usar entrega expressa
     */
    public boolean canUseExpressDelivery() {
        return customer != null && customer.canUseExpressDelivery();
    }
}