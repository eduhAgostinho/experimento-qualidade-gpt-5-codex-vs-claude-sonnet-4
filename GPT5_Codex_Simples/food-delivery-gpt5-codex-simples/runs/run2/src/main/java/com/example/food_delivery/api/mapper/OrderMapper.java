package com.example.food_delivery.api.mapper;

import com.example.food_delivery.api.dto.request.OrderCreateRequest;
import com.example.food_delivery.api.dto.request.OrderItemModifierRequest;
import com.example.food_delivery.api.dto.request.OrderItemRequest;
import com.example.food_delivery.api.dto.response.CustomerSummaryResponse;
import com.example.food_delivery.api.dto.response.KitchenJobResponse;
import com.example.food_delivery.api.dto.response.OrderItemModifierResponse;
import com.example.food_delivery.api.dto.response.OrderItemResponse;
import com.example.food_delivery.api.dto.response.OrderResponse;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.Order;
import com.example.food_delivery.domain.model.OrderItem;
import com.example.food_delivery.domain.model.OrderItemModifier;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    private final CustomerMapper customerMapper;

    public OrderMapper(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    public Order toEntity(OrderCreateRequest request) {
        Order order = new Order();
        Customer customer = new Customer();
        customer.setId(request.customerId());
        order.setCustomer(customer);
        order.setDeliveryType(request.deliveryType());

        List<OrderItem> items = request.items().stream()
                .map(this::toOrderItem)
                .collect(Collectors.toList());
        items.forEach(order::addItem);

        return order;
    }

    public int extractPointsToUse(OrderCreateRequest request) {
        return Objects.requireNonNullElse(request.pointsToUse(), 0);
    }

    public OrderResponse toResponse(Order order) {
        CustomerSummaryResponse customer = customerMapper.toSummary(order.getCustomer());
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toOrderItemResponse)
                .collect(Collectors.toList());
        KitchenJobResponse kitchenJob = toKitchenJobResponse(order.getKitchenJob());

        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getDeliveryType(),
                order.getPaymentStatus(),
                order.getSubtotal(),
                order.getModifiersTotal(),
                order.getDeliveryFee(),
                order.getDiscountTotal(),
                order.getTotal(),
                order.getPointsUsed(),
                order.getPointsEarned(),
                customer,
                items,
                kitchenJob,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private OrderItem toOrderItem(OrderItemRequest request) {
        OrderItem item = new OrderItem();
        item.setName(request.name());
        item.setUnitPrice(request.unitPrice());
        item.setQuantity(request.quantity());
        List<OrderItemModifier> modifiers = Objects.requireNonNullElse(request.modifiers(), List.<OrderItemModifierRequest>of()).stream()
                .map(this::toOrderItemModifier)
                .collect(Collectors.toList());
        modifiers.forEach(item::addModifier);
        return item;
    }

    private OrderItemModifier toOrderItemModifier(OrderItemModifierRequest request) {
        OrderItemModifier modifier = new OrderItemModifier();
        modifier.setDescription(request.description());
        modifier.setPriceImpact(Objects.requireNonNullElse(request.priceImpact(), BigDecimal.ZERO));
        return modifier;
    }

    private OrderItemResponse toOrderItemResponse(OrderItem item) {
        List<OrderItemModifierResponse> modifiers = item.getModifiers().stream()
                .map(modifier -> new OrderItemModifierResponse(
                        modifier.getId(),
                        modifier.getDescription(),
                        modifier.getPriceImpact()))
                .collect(Collectors.toList());

        return new OrderItemResponse(
                item.getId(),
                item.getName(),
                item.getUnitPrice(),
                item.getQuantity(),
                modifiers
        );
    }

    private KitchenJobResponse toKitchenJobResponse(KitchenJob job) {
        if (job == null) {
            return null;
        }
        return new KitchenJobResponse(
                job.getId(),
                job.getOrder() != null ? job.getOrder().getId() : null,
                job.getStatus(),
                job.getCreatedAt(),
                job.getStartedAt(),
                job.getFinishedAt()
        );
    }
}
