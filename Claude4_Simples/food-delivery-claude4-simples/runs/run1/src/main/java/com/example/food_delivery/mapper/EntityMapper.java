package com.example.food_delivery.mapper;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.request.ItemModifierRequest;
import com.example.food_delivery.dto.request.OrderItemRequest;
import com.example.food_delivery.dto.response.*;
import com.example.food_delivery.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EntityMapper {
    
    // Customer mappings
    public Customer toEntity(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setTier(request.getTier());
        return customer;
    }
    
    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getAddress(),
            customer.getTier(),
            customer.getLoyaltyPoints(),
            customer.getCreatedAt()
        );
    }
    
    // Order mappings
    public Order toEntity(CreateOrderRequest request, Customer customer) {
        Order order = new Order();
        order.setCustomer(customer);
        order.setDeliveryType(request.getDeliveryType());
        order.setLoyaltyPointsUsed(request.getLoyaltyPointsUsed());
        
        List<OrderItem> items = request.getItems().stream()
                .map(itemRequest -> toEntity(itemRequest, order))
                .collect(Collectors.toList());
        order.setItems(items);
        
        return order;
    }
    
    public OrderItem toEntity(OrderItemRequest request, Order order) {
        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setItemName(request.getItemName());
        item.setBasePrice(request.getBasePrice());
        item.setQuantity(request.getQuantity());
        
        if (request.getModifiers() != null) {
            List<ItemModifier> modifiers = request.getModifiers().stream()
                    .map(modifierRequest -> toEntity(modifierRequest, item))
                    .collect(Collectors.toList());
            item.setModifiers(modifiers);
        } else {
            item.setModifiers(new ArrayList<>());
        }
        
        item.updateItemTotal();
        return item;
    }
    
    public ItemModifier toEntity(ItemModifierRequest request, OrderItem orderItem) {
        ItemModifier modifier = new ItemModifier();
        modifier.setOrderItem(orderItem);
        modifier.setName(request.getName());
        modifier.setPrice(request.getPrice());
        return modifier;
    }
    
    public OrderResponse toResponse(Order order) {
        CustomerResponse customerResponse = toResponse(order.getCustomer());
        
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        KitchenJobResponse kitchenJobResponse = order.getKitchenJob() != null 
                ? toResponse(order.getKitchenJob()) 
                : null;
        
        return new OrderResponse(
            order.getId(),
            customerResponse,
            itemResponses,
            kitchenJobResponse,
            order.getStatus(),
            order.getDeliveryType(),
            order.getPaymentStatus(),
            order.getSubtotal(),
            order.getDiscount(),
            order.getShippingFee(),
            order.getTotal(),
            order.getLoyaltyPointsUsed(),
            order.getCreatedAt(),
            order.getDispatchedAt(),
            order.getDeliveredAt()
        );
    }
    
    public OrderItemResponse toResponse(OrderItem item) {
        List<ItemModifierResponse> modifierResponses = item.getModifiers().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new OrderItemResponse(
            item.getId(),
            item.getItemName(),
            item.getBasePrice(),
            item.getQuantity(),
            modifierResponses,
            item.getItemTotal()
        );
    }
    
    public ItemModifierResponse toResponse(ItemModifier modifier) {
        return new ItemModifierResponse(
            modifier.getId(),
            modifier.getName(),
            modifier.getPrice()
        );
    }
    
    public KitchenJobResponse toResponse(KitchenJob job) {
        return new KitchenJobResponse(
            job.getId(),
            job.getOrder().getId(),
            job.getStatus(),
            job.getCreatedAt(),
            job.getStartedAt(),
            job.getCompletedAt()
        );
    }
}