package com.example.food_delivery.service.command;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.PaymentMethod;

import java.util.List;

public record OrderCreationCommand(Long customerId,
                                   DeliveryType deliveryType,
                                   PaymentMethod paymentMethod,
                                   int pointsToRedeem,
                                   List<OrderItemCommand> items) {
}
