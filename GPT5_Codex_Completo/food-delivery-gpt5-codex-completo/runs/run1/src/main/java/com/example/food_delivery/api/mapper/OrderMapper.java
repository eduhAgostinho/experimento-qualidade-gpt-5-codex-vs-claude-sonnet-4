package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.order.CreateOrderRequest;
import com.example.food_delivery.api.dto.order.KitchenJobSummary;
import com.example.food_delivery.api.dto.order.OrderItemModifierRequest;
import com.example.food_delivery.api.dto.order.OrderItemModifierResponse;
import com.example.food_delivery.api.dto.order.OrderItemRequest;
import com.example.food_delivery.api.dto.order.OrderItemResponse;
import com.example.food_delivery.api.dto.order.OrderResponse;
import com.example.food_delivery.domain.kitchen.KitchenJob;
import com.example.food_delivery.domain.order.CustomerOrder;
import com.example.food_delivery.domain.order.OrderItem;
import com.example.food_delivery.domain.order.OrderItemModifier;
import com.example.food_delivery.service.order.OrderService.OrderCreationCommand;
import com.example.food_delivery.service.order.OrderService.OrderItemCommand;
import com.example.food_delivery.service.order.OrderService.OrderItemModifierCommand;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderCreationCommand toCommand(CreateOrderRequest request) {
        List<OrderItemCommand> items = request.items().stream()
            .map(this::toItemCommand)
            .collect(Collectors.toList());
        return new OrderCreationCommand(
            request.customerId(),
            request.deliveryType(),
            request.paymentMethod(),
            items,
            request.pointsToRedeemOrZero()
        );
    }

    private OrderItemCommand toItemCommand(OrderItemRequest request) {
        List<OrderItemModifierCommand> modifiers = Objects.requireNonNullElse(request.modifiers(), List.<OrderItemModifierRequest>of()).stream()
            .map(mod -> new OrderItemModifierCommand(mod.name(), mod.priceImpact()))
            .collect(Collectors.toList());
        return new OrderItemCommand(request.name(), request.unitPrice(), request.quantity(), modifiers);
    }

    public OrderResponse toResponse(CustomerOrder order) {
        List<OrderItemResponse> items = order.getItems().stream()
            .map(this::toItemResponse)
            .toList();
        KitchenJobSummary summary = toKitchenSummary(order.getKitchenJob());
        return new OrderResponse(
            order.getId(),
            order.getCustomer().getId(),
            order.getStatus(),
            order.getDeliveryType(),
            order.getPaymentMethod(),
            order.getPaymentStatus(),
            order.getSubtotal(),
            order.getDiscount(),
            order.getDeliveryFee(),
            order.getTotal(),
            order.getPointsUsed(),
            order.getPointsEarned(),
            order.getCreatedAt(),
            order.getUpdatedAt(),
            items,
            summary
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        List<OrderItemModifierResponse> modifiers = item.getModifiers().stream()
            .map(this::toModifierResponse)
            .toList();
        return new OrderItemResponse(
            item.getId(),
            item.getName(),
            item.getUnitPrice(),
            item.getQuantity(),
            item.subtotalWithModifiers(),
            modifiers
        );
    }

    private OrderItemModifierResponse toModifierResponse(OrderItemModifier modifier) {
        return new OrderItemModifierResponse(modifier.getId(), modifier.getName(), modifier.getPriceImpact());
    }

    private KitchenJobSummary toKitchenSummary(KitchenJob kitchenJob) {
        if (kitchenJob == null) {
            return null;
        }
        return new KitchenJobSummary(
            kitchenJob.getId(),
            kitchenJob.getStatus(),
            kitchenJob.getCreatedAt(),
            kitchenJob.getStartedAt(),
            kitchenJob.getFinishedAt()
        );
    }
}
