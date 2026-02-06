package com.example.food_delivery.dto.response;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.domain.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for order response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private Long customerId;
    private String customerName;
    private List<OrderItemResponse> items;
    private OrderStatus status;
    private DeliveryType deliveryType;
    private PaymentStatus paymentStatus;
    private BigDecimal itemsTotal;
    private BigDecimal deliveryFee;
    private BigDecimal discountAmount;
    private BigDecimal loyaltyPointsUsed;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime dispatchedAt;
    private LocalDateTime deliveredAt;
    private KitchenJobResponse kitchenJob;
}