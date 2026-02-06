package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.CustomerSummaryResponse;
import com.example.food_delivery.api.dto.KitchenJobResponse;
import com.example.food_delivery.api.dto.OrderCreateRequest;
import com.example.food_delivery.api.dto.OrderItemModifierRequest;
import com.example.food_delivery.api.dto.OrderItemModifierResponse;
import com.example.food_delivery.api.dto.OrderItemRequest;
import com.example.food_delivery.api.dto.OrderItemResponse;
import com.example.food_delivery.api.dto.OrderPricingResponse;
import com.example.food_delivery.api.dto.OrderResponse;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.OrderItem;
import com.example.food_delivery.domain.model.RestaurantOrder;
import com.example.food_delivery.service.dto.OrderCreationCommand;
import com.example.food_delivery.service.dto.OrderItemCommand;
import com.example.food_delivery.service.dto.OrderItemModifierCommand;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    private final CustomerMapper customerMapper;

    public OrderMapper(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    public OrderCreationCommand toCommand(OrderCreateRequest request) {
        List<OrderItemCommand> items = request.getItems().stream()
                .map(this::toItemCommand)
                .toList();
        return new OrderCreationCommand(request.getCustomerId(),
                request.getDeliveryType(),
                request.getPaymentMethod(),
                request.getPointsToRedeem(),
                items);
    }

    private OrderItemCommand toItemCommand(OrderItemRequest itemRequest) {
        List<OrderItemModifierCommand> modifiers = itemRequest.getModifiers().stream()
                .map(this::toModifierCommand)
                .collect(Collectors.toList());
        return new OrderItemCommand(itemRequest.getName(),
                itemRequest.getUnitPrice(),
                itemRequest.getQuantity(),
                modifiers);
    }

    private OrderItemModifierCommand toModifierCommand(OrderItemModifierRequest request) {
        return new OrderItemModifierCommand(request.getName(), request.getPriceAdjustment());
    }

    public OrderResponse toResponse(RestaurantOrder order) {
        CustomerSummaryResponse customerSummary = customerMapper.toSummary(order.getCustomer());
        OrderPricingResponse pricing = new OrderPricingResponse(order.getItemsTotal(),
                order.getModifiersTotal(),
                order.getLoyaltyDiscountValue(),
                order.getPointsDiscountValue(),
                order.getDeliveryFee(),
                order.getTotalValue(),
                order.getLoyaltyPointsUsed(),
                order.getLoyaltyPointsEarned());

        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        KitchenJobResponse job = toKitchenResponse(order.getKitchenJob());

        return new OrderResponse(order.getId(),
                order.getStatus(),
                order.getDeliveryType(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                customerSummary,
                pricing,
                items,
                job,
                order.getCreatedAt(),
                order.getLastStatusChangeAt());
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        List<OrderItemModifierResponse> modifiers = item.getModifiers().stream()
                .map(modifier -> new OrderItemModifierResponse(modifier.getName(), modifier.getPriceAdjustment()))
                .toList();
        return new OrderItemResponse(item.getId(),
                item.getName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getModifiersTotal(),
                item.getTotalValue(),
                modifiers);
    }

    private KitchenJobResponse toKitchenResponse(KitchenJob job) {
        if (job == null) {
            return null;
        }
        return new KitchenJobResponse(job.getId(),
                job.getOrder().getId(),
                job.getStatus(),
                job.getCreatedAt(),
                job.getStartedAt(),
                job.getFinishedAt());
    }
}
