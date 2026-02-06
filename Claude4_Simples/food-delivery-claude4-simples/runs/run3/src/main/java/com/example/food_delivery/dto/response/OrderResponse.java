package com.example.food_delivery.dto.response;

import com.example.food_delivery.enums.DeliveryType;
import com.example.food_delivery.enums.OrderStatus;
import com.example.food_delivery.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {
    private Long id;
    private CustomerResponse customer;
    private List<OrderItemResponse> items;
    private KitchenJobResponse kitchenJob;
    private OrderStatus status;
    private DeliveryType deliveryType;
    private PaymentStatus paymentStatus;
    private BigDecimal itemsTotal;
    private BigDecimal discount;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}