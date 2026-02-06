package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.*;
import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.request.CreateOrderItemRequest;
import com.example.food_delivery.dto.request.CreateOrderItemModifierRequest;
import com.example.food_delivery.dto.response.*;
import com.example.food_delivery.exception.BusinessRuleException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.repository.MenuItemRepository;
import com.example.food_delivery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final KitchenService kitchenService;

    /**
     * Creates a new order
     * @param request create order request
     * @return order response
     */
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer ID: {}", request.getCustomerId());

        Customer customer = customerService.getCustomerEntityById(request.getCustomerId());
        
        Order order = Order.builder()
                .customer(customer)
                .paymentMethod(request.getPaymentMethod())
                .deliveryType(request.getDeliveryType())
                .items(new ArrayList<>())
                .build();

        // Validate express delivery
        order.validateExpressDelivery();

        // Add items to order
        for (CreateOrderItemRequest itemRequest : request.getItems()) {
            OrderItem orderItem = createOrderItem(itemRequest, order);
            order.addItem(orderItem);
        }

        // Calculate total amount
        order.calculateTotalAmount();

        Order savedOrder = orderRepository.save(order);

        // Create kitchen job
        kitchenService.createKitchenJob(savedOrder);

        log.info("Order created successfully with ID: {}", savedOrder.getId());

        return mapToResponse(savedOrder);
    }

    /**
     * Retrieves an order by ID
     * @param id order ID
     * @return order response
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        log.info("Retrieving order with ID: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

        return mapToResponse(order);
    }

    /**
     * Dispatches an order (marks as SAIU_PARA_ENTREGA)
     * @param id order ID
     * @return order response
     */
    public OrderResponse dispatchOrder(Long id) {
        log.info("Dispatching order with ID: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

        order.dispatch();
        Order savedOrder = orderRepository.save(order);

        log.info("Order dispatched successfully with ID: {}", savedOrder.getId());

        return mapToResponse(savedOrder);
    }

    /**
     * Delivers an order (marks as ENTREGUE)
     * @param id order ID
     * @return order response
     */
    public OrderResponse deliverOrder(Long id) {
        log.info("Delivering order with ID: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

        order.deliver();
        Order savedOrder = orderRepository.save(order);

        log.info("Order delivered successfully with ID: {}", savedOrder.getId());

        return mapToResponse(savedOrder);
    }

    /**
     * Creates an order item from request
     * @param itemRequest item request
     * @param order parent order
     * @return order item
     */
    private OrderItem createOrderItem(CreateOrderItemRequest itemRequest, Order order) {
        MenuItem menuItem = menuItemRepository.findById(itemRequest.getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemRequest.getMenuItemId()));

        if (!menuItem.getAvailable()) {
            throw new BusinessRuleException("Menu item is not available: " + menuItem.getName());
        }

        OrderItem orderItem = OrderItem.builder()
                .menuItem(menuItem)
                .quantity(itemRequest.getQuantity())
                .unitPrice(menuItem.getPrice())
                .order(order)
                .modifiers(new ArrayList<>())
                .build();

        // Add modifiers if present
        if (itemRequest.getModifiers() != null) {
            for (CreateOrderItemModifierRequest modifierRequest : itemRequest.getModifiers()) {
                OrderItemModifier modifier = OrderItemModifier.builder()
                        .name(modifierRequest.getName())
                        .additionalPrice(modifierRequest.getAdditionalPrice())
                        .orderItem(orderItem)
                        .build();
                orderItem.addModifier(modifier);
            }
        }

        return orderItem;
    }

    /**
     * Maps Order entity to OrderResponse DTO
     * @param order order entity
     * @return order response DTO
     */
    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customer(mapCustomerToResponse(order.getCustomer()))
                .status(order.getStatus())
                .deliveryType(order.getDeliveryType())
                .paymentMethod(order.getPaymentMethod())
                .itemsTotal(order.getItemsTotal())
                .deliveryFee(order.getDeliveryFee())
                .discount(order.getDiscount())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .dispatchedAt(order.getDispatchedAt())
                .deliveredAt(order.getDeliveredAt())
                .paymentConfirmed(order.getPaymentConfirmed())
                .items(order.getItems().stream().map(this::mapOrderItemToResponse).collect(Collectors.toList()))
                .kitchenJob(order.getKitchenJob() != null ? mapKitchenJobToResponse(order.getKitchenJob()) : null)
                .build();
    }

    private CustomerResponse mapCustomerToResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .customerType(customer.getCustomerType())
                .loyaltyPoints(customer.getLoyaltyPoints())
                .createdAt(customer.getCreatedAt())
                .build();
    }

    private OrderItemResponse mapOrderItemToResponse(OrderItem orderItem) {
        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .menuItem(mapMenuItemToResponse(orderItem.getMenuItem()))
                .quantity(orderItem.getQuantity())
                .unitPrice(orderItem.getUnitPrice())
                .totalPrice(orderItem.getTotalPrice())
                .modifiers(orderItem.getModifiers().stream()
                        .map(this::mapOrderItemModifierToResponse)
                        .collect(Collectors.toList()))
                .build();
    }

    private MenuItemResponse mapMenuItemToResponse(MenuItem menuItem) {
        return MenuItemResponse.builder()
                .id(menuItem.getId())
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .price(menuItem.getPrice())
                .available(menuItem.getAvailable())
                .category(menuItem.getCategory())
                .build();
    }

    private OrderItemModifierResponse mapOrderItemModifierToResponse(OrderItemModifier modifier) {
        return OrderItemModifierResponse.builder()
                .id(modifier.getId())
                .name(modifier.getName())
                .additionalPrice(modifier.getAdditionalPrice())
                .build();
    }

    private KitchenJobResponse mapKitchenJobToResponse(KitchenJob kitchenJob) {
        return KitchenJobResponse.builder()
                .id(kitchenJob.getId())
                .orderId(kitchenJob.getOrder().getId())
                .status(kitchenJob.getStatus())
                .createdAt(kitchenJob.getCreatedAt())
                .startedAt(kitchenJob.getStartedAt())
                .finishedAt(kitchenJob.getFinishedAt())
                .notes(kitchenJob.getNotes())
                .estimatedPreparationTime(kitchenJob.getEstimatedPreparationTime())
                .build();
    }
}