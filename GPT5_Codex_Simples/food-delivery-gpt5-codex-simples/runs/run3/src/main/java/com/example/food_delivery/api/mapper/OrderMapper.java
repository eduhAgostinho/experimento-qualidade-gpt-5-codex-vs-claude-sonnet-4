package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.CreateOrderRequest;
import com.example.food_delivery.api.dto.KitchenJobResponse;
import com.example.food_delivery.api.dto.OrderItemModifierResponse;
import com.example.food_delivery.api.dto.OrderItemRequest;
import com.example.food_delivery.api.dto.OrderItemResponse;
import com.example.food_delivery.api.dto.OrderResponse;
import com.example.food_delivery.api.dto.CustomerSummaryResponse;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.OrderItem;
import com.example.food_delivery.domain.model.OrderItemModifier;

import java.util.List;

public final class OrderMapper {

    private OrderMapper() {
    }

    public static CustomerOrder toEntity(CreateOrderRequest request) {
        CustomerOrder order = new CustomerOrder();
        order.setDeliveryType(request.deliveryType());
        order.setPaymentMethod(request.paymentMethod());

        request.items().forEach(itemRequest -> {
            OrderItem item = toEntity(itemRequest);
            order.addItem(item);
        });

        return order;
    }

    private static OrderItem toEntity(OrderItemRequest request) {
        OrderItem item = new OrderItem();
        item.setName(request.name());
        item.setDescription(request.description());
        item.setUnitPrice(request.unitPrice());
        item.setQuantity(request.quantity());

        if (request.modifiers() != null) {
            request.modifiers().forEach(modifierRequest -> {
                OrderItemModifier modifier = new OrderItemModifier();
                modifier.setDescription(modifierRequest.description());
                modifier.setPriceChange(modifierRequest.priceChange());
                item.addModifier(modifier);
            });
        }
        return item;
    }

    public static OrderResponse toResponse(CustomerOrder order) {
        return new OrderResponse(
                order.getId(),
                order.getCode(),
                order.getStatus(),
                order.getDeliveryType(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                order.getSubtotal(),
                order.getDiscountAmount(),
                order.getShippingFee(),
                order.getTotalAmount(),
                order.getLoyaltyPointsRedeemed(),
                order.getCreatedAt(),
                order.getDispatchedAt(),
                order.getDeliveredAt(),
                toKitchenJobResponse(order.getKitchenJob()),
                new CustomerSummaryResponse(
                        order.getCustomer().getId(),
                        order.getCustomer().getName(),
                        order.getCustomer().getEmail()
                ),
                toItemResponses(order.getItems())
        );
    }

    private static KitchenJobResponse toKitchenJobResponse(KitchenJob job) {
        if (job == null) {
            return null;
        }
        return new KitchenJobResponse(
                job.getId(),
                job.getStatus(),
                job.getCreatedAt(),
                job.getStartedAt(),
                job.getFinishedAt()
        );
    }

    private static List<OrderItemResponse> toItemResponses(List<OrderItem> items) {
        return items.stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    private static OrderItemResponse toResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.calculateUnitTotalWithModifiers(),
                item.calculateTotal(),
                item.getModifiers().stream()
                        .map(OrderMapper::toResponse)
                        .toList()
        );
    }

    private static OrderItemModifierResponse toResponse(OrderItemModifier modifier) {
        return new OrderItemModifierResponse(
                modifier.getId(),
                modifier.getDescription(),
                modifier.getPriceChange()
        );
    }
}
