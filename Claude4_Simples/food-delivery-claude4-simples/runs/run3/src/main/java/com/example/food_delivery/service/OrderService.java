package com.example.food_delivery.service;

import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.response.*;
import com.example.food_delivery.entity.*;
import com.example.food_delivery.enums.*;
import com.example.food_delivery.mapper.CustomerMapper;
import com.example.food_delivery.mapper.OrderItemMapper;
import com.example.food_delivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final OrderItemRepository orderItemRepository;
    private final KitchenJobRepository kitchenJobRepository;
    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private final OrderItemMapper orderItemMapper;
    
    public OrderResponse createOrder(CreateOrderRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + request.getCustomerId()));
        
        // Validate delivery type for customer
        validateDeliveryType(request.getDeliveryType(), customer.getLoyaltyLevel());
        
        Order order = new Order();
        order.setCustomer(customer);
        order.setDeliveryType(request.getDeliveryType());
        
        // Save order first to get ID
        Order savedOrder = orderRepository.save(order);
        
        // Create order items
        List<OrderItem> orderItems = request.getItems().stream()
                .map(itemRequest -> {
                    OrderItem orderItem = orderItemMapper.toEntity(itemRequest);
                    orderItem.setOrder(savedOrder);
                    return orderItem;
                })
                .collect(Collectors.toList());
        
        orderItemRepository.saveAll(orderItems);
        savedOrder.setItems(orderItems);
        
        // Calculate totals
        calculateOrderTotals(savedOrder);
        
        // Create kitchen job
        KitchenJob kitchenJob = new KitchenJob();
        kitchenJob.setOrder(savedOrder);
        kitchenJob.setStatus(KitchenJobStatus.NA_FILA);
        KitchenJob savedKitchenJob = kitchenJobRepository.save(kitchenJob);
        savedOrder.setKitchenJob(savedKitchenJob);
        
        Order finalOrder = orderRepository.save(savedOrder);
        return toOrderResponse(finalOrder);
    }
    
    private void validateDeliveryType(DeliveryType deliveryType, LoyaltyLevel loyaltyLevel) {
        if (deliveryType == DeliveryType.EXPRESS && 
            loyaltyLevel != LoyaltyLevel.VIP && loyaltyLevel != LoyaltyLevel.VIP_PLUS) {
            throw new IllegalArgumentException("EXPRESS delivery is only available for VIP and VIP+ customers");
        }
    }
    
    private void calculateOrderTotals(Order order) {
        // Calculate items total
        BigDecimal itemsTotal = order.getItems().stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        order.setItemsTotal(itemsTotal);
        
        // Calculate discount based on loyalty level
        BigDecimal discount = calculateDiscount(order);
        order.setDiscount(discount);
        
        // Calculate shipping fee
        BigDecimal shippingFee = calculateShippingFee(order);
        order.setShippingFee(shippingFee);
        
        // Calculate total amount
        BigDecimal totalAmount = itemsTotal.subtract(discount).add(shippingFee);
        order.setTotalAmount(totalAmount);
    }
    
    private BigDecimal calculateDiscount(Order order) {
        Customer customer = order.getCustomer();
        BigDecimal itemsTotal = order.getItemsTotal();
        
        if (customer.getLoyaltyLevel() == LoyaltyLevel.VIP && itemsTotal.compareTo(new BigDecimal("30.00")) > 0) {
            return itemsTotal.multiply(new BigDecimal("0.05")); // 5% discount
        } else if (customer.getLoyaltyLevel() == LoyaltyLevel.VIP_PLUS) {
            return itemsTotal.multiply(new BigDecimal("0.10")); // 10% discount
        }
        
        return BigDecimal.ZERO;
    }
    
    private BigDecimal calculateShippingFee(Order order) {
        Customer customer = order.getCustomer();
        
        // Free shipping for VIP and VIP+ customers
        if (customer.getLoyaltyLevel() == LoyaltyLevel.VIP || 
            customer.getLoyaltyLevel() == LoyaltyLevel.VIP_PLUS) {
            return BigDecimal.ZERO;
        }
        
        return new BigDecimal("10.00");
    }
    
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));
        return toOrderResponse(order);
    }
    
    public OrderResponse dispatchOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.CRIADO) {
            throw new IllegalStateException("Order can only be dispatched from CRIADO status");
        }
        
        // Check if kitchen job is ready
        if (order.getKitchenJob().getStatus() != KitchenJobStatus.PRONTO) {
            throw new IllegalStateException("Order can only be dispatched when kitchen job is PRONTO");
        }
        
        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);
        Order savedOrder = orderRepository.save(order);
        return toOrderResponse(savedOrder);
    }
    
    public OrderResponse deliverOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new IllegalStateException("Order can only be delivered from SAIU_PARA_ENTREGA status");
        }
        
        order.setStatus(OrderStatus.ENTREGUE);
        order.setPaymentStatus(PaymentStatus.CASH);
        
        // Award loyalty points (1 point per R$10)
        Integer loyaltyPoints = order.getTotalAmount().divide(new BigDecimal("10")).intValue();
        customerService.addLoyaltyPoints(order.getCustomer().getId(), loyaltyPoints);
        
        Order savedOrder = orderRepository.save(order); 
        return toOrderResponse(savedOrder);
    }
    
    private OrderResponse toOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setCustomer(customerMapper.toResponse(order.getCustomer()));
        response.setItems(order.getItems().stream()
                .map(orderItemMapper::toResponse)
                .collect(Collectors.toList()));
        
        if (order.getKitchenJob() != null) {
            KitchenJobResponse kitchenJobResponse = new KitchenJobResponse();
            kitchenJobResponse.setId(order.getKitchenJob().getId());
            kitchenJobResponse.setOrderId(order.getId());
            kitchenJobResponse.setStatus(order.getKitchenJob().getStatus());
            kitchenJobResponse.setNotes(order.getKitchenJob().getNotes());
            kitchenJobResponse.setCreatedAt(order.getKitchenJob().getCreatedAt());
            kitchenJobResponse.setUpdatedAt(order.getKitchenJob().getUpdatedAt());
            kitchenJobResponse.setStartedAt(order.getKitchenJob().getStartedAt());
            kitchenJobResponse.setFinishedAt(order.getKitchenJob().getFinishedAt());
            response.setKitchenJob(kitchenJobResponse);
        }
        
        response.setStatus(order.getStatus());
        response.setDeliveryType(order.getDeliveryType());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setItemsTotal(order.getItemsTotal());
        response.setDiscount(order.getDiscount());
        response.setShippingFee(order.getShippingFee());
        response.setTotalAmount(order.getTotalAmount());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        
        return response;
    }
}