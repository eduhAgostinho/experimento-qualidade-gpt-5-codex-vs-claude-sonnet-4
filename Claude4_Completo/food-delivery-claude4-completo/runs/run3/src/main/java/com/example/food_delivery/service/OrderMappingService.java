package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.Order;
import com.example.food_delivery.domain.entity.OrderItem;
import com.example.food_delivery.dto.response.*;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Service para mapeamento de entidades Order para DTOs
 */
@Service
public class OrderMappingService {

    /**
     * Mapeia Order para OrderResponse
     */
    public OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomer().getId())
                .customerName(order.getCustomer().getName())
                .status(order.getStatus())
                .deliveryType(order.getDeliveryType())
                .paymentType(order.getPaymentType())
                .subtotal(order.getSubtotal())
                .shippingFee(order.getShippingFee())
                .discountAmount(order.getDiscountAmount())
                .loyaltyPointsUsed(order.getLoyaltyPointsUsed())
                .totalAmount(order.getTotalAmount())
                .deliveryAddress(order.getDeliveryAddress())
                .estimatedDeliveryTime(order.getEstimatedDeliveryTime())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .dispatchedAt(order.getDispatchedAt())
                .deliveredAt(order.getDeliveredAt())
                .items(order.getItems().stream()
                        .map(this::mapOrderItemToResponse)
                        .collect(Collectors.toList()))
                .kitchenJob(order.getKitchenJob() != null ? 
                        mapKitchenJobToResponse(order.getKitchenJob()) : null)
                .build();
    }

    /**
     * Mapeia OrderItem para OrderItemResponse
     */
    private OrderItemResponse mapOrderItemToResponse(OrderItem orderItem) {
        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .menuItemName(orderItem.getMenuItem().getName())
                .quantity(orderItem.getQuantity())
                .unitPrice(orderItem.getUnitPrice())
                .totalPrice(orderItem.getTotalPrice())
                .specialInstructions(orderItem.getSpecialInstructions())
                .appliedModifiers(orderItem.getAppliedModifiers().stream()
                        .map(modifier -> ModifierResponse.builder()
                                .id(modifier.getId())
                                .name(modifier.getName())
                                .description(modifier.getDescription())
                                .priceChange(modifier.getPriceChange())
                                .available(modifier.getAvailable())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    /**
     * Mapeia KitchenJob para KitchenJobResponse
     */
    private KitchenJobResponse mapKitchenJobToResponse(com.example.food_delivery.domain.entity.KitchenJob kitchenJob) {
        return KitchenJobResponse.builder()
                .id(kitchenJob.getId())
                .orderId(kitchenJob.getOrder().getId())
                .status(kitchenJob.getStatus())
                .estimatedPreparationTimeMinutes(kitchenJob.getEstimatedPreparationTimeMinutes())
                .priorityLevel(kitchenJob.getPriorityLevel())
                .notes(kitchenJob.getNotes())
                .createdAt(kitchenJob.getCreatedAt())
                .updatedAt(kitchenJob.getUpdatedAt())
                .startedAt(kitchenJob.getStartedAt())
                .finishedAt(kitchenJob.getFinishedAt())
                .build();
    }
}