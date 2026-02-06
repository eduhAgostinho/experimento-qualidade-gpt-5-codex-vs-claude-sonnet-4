package com.example.food_delivery.mapper;

import com.example.food_delivery.dto.request.OrderItemRequest;
import com.example.food_delivery.dto.response.OrderItemResponse;
import com.example.food_delivery.entity.OrderItem;
import org.springframework.stereotype.Component;

@Component
public class OrderItemMapper {
    
    public OrderItem toEntity(OrderItemRequest request) {
        OrderItem orderItem = new OrderItem();
        orderItem.setName(request.getName());
        orderItem.setDescription(request.getDescription());
        orderItem.setUnitPrice(request.getUnitPrice());
        orderItem.setQuantity(request.getQuantity());
        orderItem.setModifiers(request.getModifiers());
        orderItem.setModifiersPrice(request.getModifiersPrice());
        return orderItem;
    }
    
    public OrderItemResponse toResponse(OrderItem orderItem) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(orderItem.getId());
        response.setName(orderItem.getName());
        response.setDescription(orderItem.getDescription());
        response.setUnitPrice(orderItem.getUnitPrice());
        response.setQuantity(orderItem.getQuantity());
        response.setModifiers(orderItem.getModifiers());
        response.setModifiersPrice(orderItem.getModifiersPrice());
        response.setTotalPrice(orderItem.getTotalPrice());
        return response;
    }
}