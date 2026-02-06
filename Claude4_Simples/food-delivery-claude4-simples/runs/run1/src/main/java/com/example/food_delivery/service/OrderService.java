package com.example.food_delivery.service;

import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.response.OrderResponse;
import com.example.food_delivery.entity.Customer;
import com.example.food_delivery.entity.KitchenJob;
import com.example.food_delivery.entity.Order;
import com.example.food_delivery.entity.OrderItem;
import com.example.food_delivery.enums.DeliveryType;
import com.example.food_delivery.enums.OrderStatus;
import com.example.food_delivery.enums.PaymentStatus;
import com.example.food_delivery.mapper.EntityMapper;
import com.example.food_delivery.repository.KitchenJobRepository;
import com.example.food_delivery.repository.OrderRepository;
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
    private final KitchenJobRepository kitchenJobRepository;
    private final CustomerService customerService;
    private final EntityMapper entityMapper;
    
    public OrderResponse createOrder(CreateOrderRequest request) {
        Customer customer = customerService.findCustomerEntityById(request.getCustomerId());
        
        // Validate delivery type for VIP/VIP+ customers
        if (request.getDeliveryType() == DeliveryType.EXPRESS && 
            customer.getTier() == com.example.food_delivery.enums.CustomerTier.REGULAR) {
            throw new IllegalArgumentException("Entrega EXPRESS disponível apenas para clientes VIP ou VIP+");
        }
        
        // Validate loyalty points usage
        if (request.getLoyaltyPointsUsed() > customer.getLoyaltyPoints()) {
            throw new IllegalArgumentException("Pontos de fidelidade insuficientes");
        }
        
        Order order = entityMapper.toEntity(request, customer);
        
        // Calculate item totals
        for (OrderItem item : order.getItems()) {
            item.updateItemTotal();
        }
        
        // Calculate order total
        order.calculateTotal();
        
        // Apply loyalty points discount (1 point = R$ 1.00)
        if (request.getLoyaltyPointsUsed() > 0) {
            BigDecimal pointsDiscount = new BigDecimal(request.getLoyaltyPointsUsed());
            order.setTotal(order.getTotal().subtract(pointsDiscount));
            customer.deductLoyaltyPoints(request.getLoyaltyPointsUsed());
        }
        
        Order savedOrder = orderRepository.save(order);
        
        // Create kitchen job
        KitchenJob kitchenJob = new KitchenJob();
        kitchenJob.setOrder(savedOrder);
        kitchenJobRepository.save(kitchenJob);
        
        savedOrder.setKitchenJob(kitchenJob);
        
        return entityMapper.toResponse(savedOrder);
    }
    
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado com ID: " + id));
        return entityMapper.toResponse(order);
    }
    
    public OrderResponse dispatchOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado com ID: " + id));
        
        if (!order.canDispatch()) {
            throw new IllegalArgumentException("Pedido não pode ser despachado. Status atual: " + 
                order.getStatus() + ", Status da cozinha: " + 
                (order.getKitchenJob() != null ? order.getKitchenJob().getStatus() : "N/A"));
        }
        
        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);
        order.setDispatchedAt(LocalDateTime.now());
        
        Order savedOrder = orderRepository.save(order);
        return entityMapper.toResponse(savedOrder);
    }
    
    public OrderResponse deliverOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado com ID: " + id));
        
        if (!order.canDeliver()) {
            throw new IllegalArgumentException("Pedido não pode ser entregue. Status atual: " + order.getStatus());
        }
        
        order.setStatus(OrderStatus.ENTREGUE);
        order.setDeliveredAt(LocalDateTime.now());
        order.setPaymentStatus(PaymentStatus.CASH);
        
        // Grant loyalty points (1 point per R$ 10.00)
        Integer pointsToGrant = order.getTotal().divide(new BigDecimal("10")).intValue();
        order.getCustomer().addLoyaltyPoints(pointsToGrant);
        
        Order savedOrder = orderRepository.save(order);
        return entityMapper.toResponse(savedOrder);
    }
    
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(entityMapper::toResponse)
                .collect(Collectors.toList());
    }
}