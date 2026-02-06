package com.example.food_delivery.dto.response;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.domain.enums.PaymentMethod;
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
    private CustomerResponse customer;
    private OrderStatus status;
    private DeliveryType deliveryType;
    private PaymentMethod paymentMethod;
    private BigDecimal itemsTotal;
    private BigDecimal deliveryFee;
    private BigDecimal discount;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime dispatchedAt;
    private LocalDateTime deliveredAt;
    private Boolean paymentConfirmed;
    private List<OrderItemResponse> items;
    private KitchenJobResponse kitchenJob;
}