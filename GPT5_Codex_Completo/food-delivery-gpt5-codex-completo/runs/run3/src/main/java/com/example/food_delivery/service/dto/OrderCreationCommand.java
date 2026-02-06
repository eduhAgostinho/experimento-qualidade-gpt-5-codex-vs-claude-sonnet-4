package com.example.food_delivery.service.dto;

import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.PaymentMethod;
import java.util.List;

public record OrderCreationCommand(Long customerId,
                                   DeliveryType deliveryType,
                                   PaymentMethod paymentMethod,
                                   int pointsToRedeem,
                                   List<OrderItemCommand> items) {
}
