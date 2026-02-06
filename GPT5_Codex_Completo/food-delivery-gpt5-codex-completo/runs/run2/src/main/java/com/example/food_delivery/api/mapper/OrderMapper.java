package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.KitchenJobResponse;
import com.example.food_delivery.api.dto.OrderCreateRequest;
import com.example.food_delivery.api.dto.OrderItemModifierRequest;
import com.example.food_delivery.api.dto.OrderItemModifierResponse;
import com.example.food_delivery.api.dto.OrderItemRequest;
import com.example.food_delivery.api.dto.OrderItemResponse;
import com.example.food_delivery.api.dto.OrderResponse;
import com.example.food_delivery.api.dto.PaymentResponse;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.domain.model.OrderItem;
import com.example.food_delivery.domain.model.OrderItemModifier;
import com.example.food_delivery.domain.model.Payment;
import com.example.food_delivery.service.command.OrderCreationCommand;
import com.example.food_delivery.service.command.OrderItemCommand;
import com.example.food_delivery.service.command.OrderItemModifierCommand;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    private final KitchenJobMapper kitchenJobMapper;

    public OrderMapper(KitchenJobMapper kitchenJobMapper) {
        this.kitchenJobMapper = kitchenJobMapper;
    }

    public OrderCreationCommand toCommand(OrderCreateRequest request) {
        List<OrderItemCommand> itemCommands = request.items().stream()
                .map(this::toItemCommand)
                .toList();
        return new OrderCreationCommand(
                request.customerId(),
                request.deliveryType(),
                request.paymentMethod(),
                request.pointsToRedeem(),
                itemCommands
        );
    }

    private OrderItemCommand toItemCommand(OrderItemRequest request) {
        List<OrderItemModifierCommand> modifiers = request.modifiers() == null ? List.of() :
                request.modifiers().stream()
                        .map(this::toModifierCommand)
                        .toList();
        return new OrderItemCommand(
                request.itemName(),
                request.unitPrice(),
                request.quantity(),
                modifiers
        );
    }

    private OrderItemModifierCommand toModifierCommand(OrderItemModifierRequest request) {
        return new OrderItemModifierCommand(request.description(), request.priceDelta());
    }

    public OrderResponse toResponse(CustomerOrder order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(this::toItemResponse)
                .toList();
        PaymentResponse paymentResponse = toPaymentResponse(order.getPayment());
        KitchenJobResponse jobResponse = kitchenJobMapper.toResponse(order.getKitchenJob());
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                order.getStatus(),
                order.getDeliveryType(),
                order.getSubtotal(),
                order.getShippingFee(),
                order.getLoyaltyDiscount(),
                order.getTotal(),
                order.getPointsRedeemed(),
                order.getPointsEarned(),
                order.getCreatedAt(),
                order.getDispatchedAt(),
                order.getDeliveredAt(),
                itemResponses,
                paymentResponse,
                jobResponse
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        List<OrderItemModifierResponse> modifierResponses = item.getModifiers().stream()
                .map(this::toModifierResponse)
                .toList();
        return new OrderItemResponse(
                item.getId(),
                item.getItemName(),
                item.getUnitPrice(),
                item.getQuantity(),
                modifierResponses,
                item.calculateTotal()
        );
    }

    private OrderItemModifierResponse toModifierResponse(OrderItemModifier modifier) {
        return new OrderItemModifierResponse(
                modifier.getId(),
                modifier.getDescription(),
                modifier.getPriceDelta()
        );
    }

    private PaymentResponse toPaymentResponse(Payment payment) {
        if (payment == null) {
            return null;
        }
        return new PaymentResponse(
                payment.getId(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getAmount()
        );
    }
}
