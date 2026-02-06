package com.example.fooddelivery.api.mapper;

import com.example.fooddelivery.api.dto.response.KitchenJobResponse;
import com.example.fooddelivery.api.dto.response.OrderItemModifierResponse;
import com.example.fooddelivery.api.dto.response.OrderItemResponse;
import com.example.fooddelivery.api.dto.response.OrderResponse;
import com.example.fooddelivery.api.dto.response.PaymentResponse;
import com.example.fooddelivery.domain.model.KitchenJob;
import com.example.fooddelivery.domain.model.Order;
import com.example.fooddelivery.domain.model.OrderItem;
import com.example.fooddelivery.domain.model.OrderItemModifier;
import com.example.fooddelivery.domain.model.Payment;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    private final CustomerMapper customerMapper;

    public OrderMapper(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    public OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getDeliveryType(),
                customerMapper.toSummary(order.getCustomer()),
                order.getSubtotal(),
                order.getModifiersTotal(),
                order.getShippingFee(),
                order.getDiscount(),
                order.getTotal(),
                order.getLoyaltyPointsUsed(),
                order.getLoyaltyPointsEarned(),
                mapItems(order.getItems()),
                mapPayment(order.getPayment()),
                mapKitchenJob(order.getKitchenJob()),
                order.getCreatedAt()
        );
    }

    private List<OrderItemResponse> mapItems(List<OrderItem> items) {
        return items.stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getName(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getItemTotal(),
                        mapModifiers(item.getModifiers())
                ))
                .collect(Collectors.toList());
    }

    private List<OrderItemModifierResponse> mapModifiers(List<OrderItemModifier> modifiers) {
        return modifiers.stream()
                .map(modifier -> new OrderItemModifierResponse(
                        modifier.getId(),
                        modifier.getDescription(),
                        modifier.getPrice()
                ))
                .collect(Collectors.toList());
    }

    private PaymentResponse mapPayment(Payment payment) {
        if (payment == null) {
            return null;
        }
        return new PaymentResponse(payment.getId(), payment.getMethod(), payment.getStatus(), payment.getAmount());
    }

    private KitchenJobResponse mapKitchenJob(KitchenJob job) {
        if (job == null) {
            return null;
        }
        return new KitchenJobResponse(job.getId(), job.getStatus());
    }
}
