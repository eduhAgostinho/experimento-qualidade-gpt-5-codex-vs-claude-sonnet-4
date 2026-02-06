package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.*;
import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.domain.enums.PaymentStatus;
import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.request.OrderItemRequest;
import com.example.food_delivery.dto.response.*;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for Order operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final MenuItemRepository menuItemRepository;
    private final ModifierRepository modifierRepository;
    private final KitchenJobRepository kitchenJobRepository;

    private static final BigDecimal DEFAULT_DELIVERY_FEE = new BigDecimal("10.00");

    /**
     * Creates a new order
     * @param request The create order request
     * @return OrderResponse with the created order data
     */
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer ID: {}", request.getCustomerId());
        
        // Validate customer exists and get customer entity
        Customer customer = customerService.findCustomerEntityById(request.getCustomerId());
        
        // Validate delivery type for customer
        validateDeliveryType(customer, request.getDeliveryType());
        
        // Create order entity
        Order order = Order.builder()
                .customer(customer)
                .deliveryType(request.getDeliveryType())
                .paymentStatus(PaymentStatus.CASH)
                .deliveryFee(DEFAULT_DELIVERY_FEE)
                .build();
        
        // Process order items
        List<OrderItem> orderItems = processOrderItems(request.getItems(), order);
        orderItems.forEach(order::addItem);
        
        // Apply loyalty benefits
        order.applyLoyaltyDiscount();
        
        // Use loyalty points if requested
        if (request.getLoyaltyPointsToUse().compareTo(BigDecimal.ZERO) > 0) {
            if (!order.useLoyaltyPoints(request.getLoyaltyPointsToUse())) {
                throw new BusinessException("Failed to use loyalty points");
            }
        }
        
        // Recalculate total
        order.calculateTotalAmount();
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        // Create kitchen job
        KitchenJob kitchenJob = KitchenJob.builder()
                .order(savedOrder)
                .build();
        kitchenJobRepository.save(kitchenJob);
        savedOrder.setKitchenJob(kitchenJob);
        
        log.info("Order created successfully with ID: {}", savedOrder.getId());
        
        return mapToOrderResponse(savedOrder);
    }

    /**
     * Finds an order by ID
     * @param id The order ID
     * @return OrderResponse with the order data
     */
    @Transactional(readOnly = true)
    public OrderResponse findOrderById(Long id) {
        log.info("Finding order by ID: {}", id);
        
        Order order = findOrderEntityById(id);
        return mapToOrderResponse(order);
    }

    /**
     * Finds all orders with pagination
     * @param pageable Pagination information
     * @return Page of OrderResponse
     */
    @Transactional(readOnly = true)
    public Page<OrderResponse> findAllOrders(Pageable pageable) {
        log.info("Finding all orders with pagination");
        
        return orderRepository.findAll(pageable)
                .map(this::mapToOrderResponse);
    }

    /**
     * Dispatches an order for delivery
     * @param orderId The order ID
     * @return Updated OrderResponse
     */
    public OrderResponse dispatchOrder(Long orderId) {
        log.info("Dispatching order ID: {}", orderId);
        
        Order order = findOrderEntityById(orderId);
        
        if (!order.dispatch()) {
            throw new BusinessException("Order cannot be dispatched. " +
                "Order must be in CRIADO status and kitchen job must be PRONTO");
        }
        
        Order savedOrder = orderRepository.save(order);
        log.info("Order dispatched successfully with ID: {}", savedOrder.getId());
        
        return mapToOrderResponse(savedOrder);
    }

    /**
     * Delivers an order
     * @param orderId The order ID
     * @return Updated OrderResponse
     */
    public OrderResponse deliverOrder(Long orderId) {
        log.info("Delivering order ID: {}", orderId);
        
        Order order = findOrderEntityById(orderId);
        
        if (!order.deliver()) {
            throw new BusinessException("Order cannot be delivered. " +
                "Order must be in SAIU_PARA_ENTREGA status");
        }
        
        Order savedOrder = orderRepository.save(order);
        log.info("Order delivered successfully with ID: {}", savedOrder.getId());
        
        return mapToOrderResponse(savedOrder);
    }

    /**
     * Validates delivery type for customer
     * @param customer The customer
     * @param deliveryType The requested delivery type
     */
    private void validateDeliveryType(Customer customer, DeliveryType deliveryType) {
        if (deliveryType == DeliveryType.EXPRESS && !customer.canUseExpressDelivery()) {
            throw new BusinessException("Express delivery is only available for VIP and VIP+ customers");
        }
    }

    /**
     * Processes order items from request
     * @param itemRequests List of order item requests
     * @param order The order entity
     * @return List of processed OrderItem entities
     */
    private List<OrderItem> processOrderItems(List<OrderItemRequest> itemRequests, Order order) {
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (OrderItemRequest itemRequest : itemRequests) {
            // Find menu item
            MenuItem menuItem = menuItemRepository.findById(itemRequest.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Menu item not found with ID: " + itemRequest.getMenuItemId()));
            
            if (!menuItem.getAvailable()) {
                throw new BusinessException("Menu item is not available: " + menuItem.getName());
            }
            
            // Find modifiers if specified
            List<Modifier> modifiers = new ArrayList<>();
            if (itemRequest.getModifierIds() != null && !itemRequest.getModifierIds().isEmpty()) {
                modifiers = modifierRepository.findByIdInAndAvailableTrue(itemRequest.getModifierIds());
                
                // Validate all requested modifiers were found
                if (modifiers.size() != itemRequest.getModifierIds().size()) {
                    throw new BusinessException("One or more modifiers are not available");
                }
            }
            
            // Create order item
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(menuItem.getPrice())
                    .modifiers(modifiers)
                    .build();
            
            orderItems.add(orderItem);
        }
        
        return orderItems;
    }

    /**
     * Finds an order entity by ID (for internal use)
     * @param id The order ID
     * @return Order entity
     * @throws ResourceNotFoundException if order not found
     */
    private Order findOrderEntityById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
    }

    /**
     * Maps Order entity to OrderResponse DTO
     * @param order The Order entity
     * @return OrderResponse DTO
     */
    private OrderResponse mapToOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomer().getId())
                .customerName(order.getCustomer().getName())
                .items(order.getItems().stream()
                        .map(this::mapToOrderItemResponse)
                        .collect(Collectors.toList()))
                .status(order.getStatus())
                .deliveryType(order.getDeliveryType())
                .paymentStatus(order.getPaymentStatus())
                .itemsTotal(order.getItemsTotal())
                .deliveryFee(order.getDeliveryFee())
            .discountAmount(order.getDiscountAmount())
                .loyaltyPointsUsed(order.getLoyaltyPointsUsed())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .dispatchedAt(order.getDispatchedAt())
                .deliveredAt(order.getDeliveredAt())
                .kitchenJob(order.getKitchenJob() != null ? mapToKitchenJobResponse(order.getKitchenJob()) : null)
                .build();
    }

    /**
     * Maps OrderItem entity to OrderItemResponse DTO
     * @param orderItem The OrderItem entity
     * @return OrderItemResponse DTO
     */
    private OrderItemResponse mapToOrderItemResponse(OrderItem orderItem) {
        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .menuItemName(orderItem.getMenuItem().getName())
                .quantity(orderItem.getQuantity())
                .unitPrice(orderItem.getUnitPrice())
                .modifiers(orderItem.getModifiers().stream()
                        .map(this::mapToModifierResponse)
                        .collect(Collectors.toList()))
                .totalPrice(orderItem.calculateTotalPrice())
                .build();
    }

    /**
     * Maps Modifier entity to ModifierResponse DTO
     * @param modifier The Modifier entity
     * @return ModifierResponse DTO
     */
    private ModifierResponse mapToModifierResponse(Modifier modifier) {
        return ModifierResponse.builder()
                .id(modifier.getId())
                .name(modifier.getName())
                .description(modifier.getDescription())
                .priceChange(modifier.getPriceChange())
                .build();
    }

    /**
     * Maps KitchenJob entity to KitchenJobResponse DTO
     * @param kitchenJob The KitchenJob entity
     * @return KitchenJobResponse DTO
     */
    private KitchenJobResponse mapToKitchenJobResponse(KitchenJob kitchenJob) {
        return KitchenJobResponse.builder()
                .id(kitchenJob.getId())
                .orderId(kitchenJob.getOrder().getId())
                .status(kitchenJob.getStatus())
                .createdAt(kitchenJob.getCreatedAt())
                .updatedAt(kitchenJob.getUpdatedAt())
                .startedAt(kitchenJob.getStartedAt())
                .finishedAt(kitchenJob.getFinishedAt())
                .preparationTimeInMinutes(kitchenJob.getPreparationTimeInMinutes())
                .build();
    }
}