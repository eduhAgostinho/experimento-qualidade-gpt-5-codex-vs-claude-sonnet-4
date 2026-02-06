package com.example.food_delivery.dto.response;

import com.example.food_delivery.enums.DeliveryType;
import com.example.food_delivery.enums.OrderStatus;
import com.example.food_delivery.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    
    private Long id;
    private CustomerResponse customer;
    private List<OrderItemResponse> items;
    private KitchenJobResponse kitchenJob;
    private OrderStatus status;
    private DeliveryType deliveryType;
    private PaymentStatus paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal shippingFee;
    private BigDecimal total;
    private Integer loyaltyPointsUsed;
    private LocalDateTime createdAt;
    private LocalDateTime dispatchedAt;
    private LocalDateTime deliveredAt;
}