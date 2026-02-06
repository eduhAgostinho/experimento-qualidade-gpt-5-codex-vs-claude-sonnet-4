package com.example.food_delivery.service;

import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.request.OrderItemRequest;
import com.example.food_delivery.dto.response.*;
import com.example.food_delivery.entity.*;
import com.example.food_delivery.enums.DeliveryType;
import com.example.food_delivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final MenuItemRepository menuItemRepository;
    private final ItemModifierRepository itemModifierRepository;
    private final KitchenJobRepository kitchenJobRepository;
    private final CustomerService customerService;

    private static final BigDecimal SHIPPING_FEE = new BigDecimal("10.00");
    private static final BigDecimal MINIMUM_VIP_DISCOUNT_AMOUNT = new BigDecimal("30.00");

    public OrderResponse createOrder(CreateOrderRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));

        // Validar tipo de entrega
        if (request.getDeliveryType() == DeliveryType.EXPRESS && !customer.canUseExpress()) {
            throw new IllegalArgumentException("Entrega express disponível apenas para clientes VIP e VIP+");
        }

        // Validar pontos de fidelidade
        if (request.getPointsToUse().compareTo(customer.getLoyaltyPoints()) > 0) {
            throw new IllegalArgumentException("Pontos insuficientes");
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setDeliveryType(request.getDeliveryType());
        order.setPointsUsed(request.getPointsToUse());

        // Processar itens do pedido
        List<OrderItem> orderItems = processOrderItems(order, request.getItems());
        order.setItems(orderItems);

        // Calcular valores
        calculateOrderTotals(order, customer);

        // Usar pontos de fidelidade
        if (request.getPointsToUse().compareTo(BigDecimal.ZERO) > 0) {
            customerService.useLoyaltyPoints(customer.getId(), request.getPointsToUse());
        }

        Order savedOrder = orderRepository.save(order);

        // Criar tarefa na cozinha
        createKitchenJob(savedOrder);

        return convertToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado"));
        return convertToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    public OrderResponse dispatchOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado"));

        // Verificar se a tarefa da cozinha está pronta
        KitchenJob kitchenJob = kitchenJobRepository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Tarefa da cozinha não encontrada"));

        if (!kitchenJob.isReady()) {
            throw new IllegalStateException("Pedido só pode sair para entrega quando estiver pronto na cozinha");
        }

        order.dispatch();
        Order savedOrder = orderRepository.save(order);
        return convertToResponse(savedOrder);
    }

    public OrderResponse deliverOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado"));

        order.deliver();
        Order savedOrder = orderRepository.save(order);

        // Conceder pontos de fidelidade
        BigDecimal loyaltyPoints = order.calculateLoyaltyPoints();
        customerService.addLoyaltyPoints(order.getCustomer().getId(), loyaltyPoints);

        return convertToResponse(savedOrder);
    }

    private List<OrderItem> processOrderItems(Order order, List<OrderItemRequest> itemRequests) {
        return itemRequests.stream().map(itemRequest -> {
            MenuItem menuItem = menuItemRepository.findById(itemRequest.getMenuItemId())
                .orElseThrow(() -> new IllegalArgumentException("Item do menu não encontrado"));

            if (!menuItem.getAvailable()) {
                throw new IllegalArgumentException("Item do menu não disponível: " + menuItem.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(menuItem.getPrice());
            orderItem.setSpecialInstructions(itemRequest.getSpecialInstructions());

            // Processar modificadores
            if (itemRequest.getModifierIds() != null && !itemRequest.getModifierIds().isEmpty()) {
                List<ItemModifier> modifiers = itemModifierRepository.findAllById(itemRequest.getModifierIds());
                
                // Verificar se todos os modificadores existem e estão disponíveis
                if (modifiers.size() != itemRequest.getModifierIds().size()) {
                    throw new IllegalArgumentException("Um ou mais modificadores não foram encontrados");
                }
                
                for (ItemModifier modifier : modifiers) {
                    if (!modifier.getAvailable()) {
                        throw new IllegalArgumentException("Modificador não disponível: " + modifier.getName());
                    }
                }
                
                orderItem.setModifiers(modifiers);
            }

            orderItem.setTotalPrice(orderItem.calculateTotalPrice());
            return orderItem;
        }).collect(Collectors.toList());
    }

    private void calculateOrderTotals(Order order, Customer customer) {
        // Calcular subtotal
        BigDecimal subtotal = order.getItems().stream()
            .map(OrderItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setSubtotal(subtotal);

        // Calcular desconto de fidelidade
        BigDecimal discount = BigDecimal.ZERO;
        if (customer.isVip() && subtotal.compareTo(MINIMUM_VIP_DISCOUNT_AMOUNT) >= 0) {
            discount = subtotal.multiply(customer.getDiscountPercentage());
        }
        order.setDiscount(discount);

        // Taxa de entrega
        BigDecimal shippingFee = customer.hasFreeShipping() ? BigDecimal.ZERO : SHIPPING_FEE;
        order.setShippingFee(shippingFee);

        // Total final
        BigDecimal total = subtotal.subtract(discount).add(shippingFee).subtract(order.getPointsUsed());
        order.setTotal(total);
    }

    private void createKitchenJob(Order order) {
        KitchenJob kitchenJob = new KitchenJob();
        kitchenJob.setOrder(order);
        kitchenJobRepository.save(kitchenJob);
    }

    private OrderResponse convertToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setCustomer(convertCustomerToResponse(order.getCustomer()));
        response.setItems(order.getItems().stream()
            .map(this::convertOrderItemToResponse)
            .collect(Collectors.toList()));
        response.setStatus(order.getStatus());
        response.setDeliveryType(order.getDeliveryType());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setSubtotal(order.getSubtotal());
        response.setDiscount(order.getDiscount());
        response.setShippingFee(order.getShippingFee());
        response.setPointsUsed(order.getPointsUsed());
        response.setTotal(order.getTotal());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setDispatchedAt(order.getDispatchedAt());
        response.setDeliveredAt(order.getDeliveredAt());
        return response;
    }

    private CustomerResponse convertCustomerToResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        response.setPhone(customer.getPhone());
        response.setAddress(customer.getAddress());
        response.setCustomerType(customer.getCustomerType());
        response.setLoyaltyPoints(customer.getLoyaltyPoints());
        response.setCreatedAt(customer.getCreatedAt());
        response.setUpdatedAt(customer.getUpdatedAt());
        return response;
    }

    private OrderItemResponse convertOrderItemToResponse(OrderItem orderItem) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(orderItem.getId());
        response.setMenuItem(convertMenuItemToResponse(orderItem.getMenuItem()));
        response.setModifiers(orderItem.getModifiers() != null ? 
            orderItem.getModifiers().stream()
                .map(this::convertModifierToResponse)
                .collect(Collectors.toList()) : null);
        response.setQuantity(orderItem.getQuantity());
        response.setUnitPrice(orderItem.getUnitPrice());
        response.setTotalPrice(orderItem.getTotalPrice());
        response.setSpecialInstructions(orderItem.getSpecialInstructions());
        return response;
    }

    private MenuItemResponse convertMenuItemToResponse(MenuItem menuItem) {
        MenuItemResponse response = new MenuItemResponse();
        response.setId(menuItem.getId());
        response.setName(menuItem.getName());
        response.setDescription(menuItem.getDescription());
        response.setPrice(menuItem.getPrice());
        response.setCategory(menuItem.getCategory());
        response.setAvailable(menuItem.getAvailable());
        return response;
    }

    private ItemModifierResponse convertModifierToResponse(ItemModifier modifier) {
        ItemModifierResponse response = new ItemModifierResponse();
        response.setId(modifier.getId());
        response.setName(modifier.getName());
        response.setDescription(modifier.getDescription());
        response.setPriceChange(modifier.getPriceChange());
        response.setAvailable(modifier.getAvailable());
        return response;
    }
}