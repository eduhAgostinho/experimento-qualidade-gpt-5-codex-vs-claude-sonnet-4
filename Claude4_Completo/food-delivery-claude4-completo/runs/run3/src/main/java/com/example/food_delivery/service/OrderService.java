package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.*;
import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.request.OrderItemRequest;
import com.example.food_delivery.dto.response.OrderResponse;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service para gerenciamento de pedidos
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final MenuItemRepository menuItemRepository;
    private final ModifierRepository modifierRepository;
    private final KitchenJobRepository kitchenJobRepository;
    private final OrderMappingService orderMappingService;

    private static final BigDecimal SHIPPING_FEE = new BigDecimal("10.00");
    private static final BigDecimal LOYALTY_POINTS_RATE = new BigDecimal("10.00"); // 1 ponto a cada R$10

    /**
     * Cria um novo pedido
     */
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Criando pedido para cliente ID: {}", request.getCustomerId());

        // Busca cliente
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", request.getCustomerId()));

        // Valida tipo de entrega
        validateDeliveryType(request.getDeliveryType(), customer);

        // Cria o pedido
        Order order = Order.builder()
                .customer(customer)
                .deliveryType(request.getDeliveryType())
                .deliveryAddress(request.getDeliveryAddress() != null ? 
                    request.getDeliveryAddress() : customer.getAddress())
                .shippingFee(calculateShippingFee(customer, request.getDeliveryType()))
                .build();

        // Adiciona itens
        List<OrderItem> orderItems = createOrderItems(order, request.getItems());
        order.setItems(orderItems);

        // Calcula valores
        order.calculateTotalAmount();

        // Aplica desconto de fidelidade
        applyLoyaltyDiscount(order, customer);

        // Usa pontos de fidelidade se solicitado
        if (request.getLoyaltyPointsToUse() != null && 
            request.getLoyaltyPointsToUse().compareTo(BigDecimal.ZERO) > 0) {
            useLoyaltyPoints(order, customer, request.getLoyaltyPointsToUse());
        }

        // Recalcula total após descontos
        order.calculateTotalAmount();

        // Salva o pedido
        Order savedOrder = orderRepository.save(order);

        // Cria tarefa da cozinha
        createKitchenJob(savedOrder);

        log.info("Pedido criado com sucesso. ID: {}", savedOrder.getId());
        return orderMappingService.mapToResponse(savedOrder);
    }

    /**
     * Busca pedido por ID
     */
    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        log.debug("Buscando pedido por ID: {}", id);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "id", id));
        
        return orderMappingService.mapToResponse(order);
    }

    /**
     * Lista pedidos com paginação
     */
    @Transactional(readOnly = true)
    public Page<OrderResponse> findAll(Pageable pageable) {
        log.debug("Listando pedidos com paginação: {}", pageable);
        
        return orderRepository.findAll(pageable)
                .map(orderMappingService::mapToResponse);
    }

    /**
     * Despacha pedido (muda status para SAIU_PARA_ENTREGA)
     */
    public OrderResponse dispatchOrder(Long orderId) {
        log.info("Despachando pedido ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "id", orderId));

        try {
            order.dispatch();
            Order savedOrder = orderRepository.save(order);
            
            log.info("Pedido despachado com sucesso. ID: {}", orderId);
            return orderMappingService.mapToResponse(savedOrder);
        } catch (IllegalStateException e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * Entrega pedido (muda status para ENTREGUE)
     */
    public OrderResponse deliverOrder(Long orderId) {
        log.info("Entregando pedido ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "id", orderId));

        try {
            order.deliver();
            
            // Adiciona pontos de fidelidade ao cliente
            BigDecimal loyaltyPointsEarned = order.calculateLoyaltyPointsEarned();
            if (loyaltyPointsEarned.compareTo(BigDecimal.ZERO) > 0) {
                order.getCustomer().addLoyaltyPoints(loyaltyPointsEarned);
                customerRepository.save(order.getCustomer());
                log.info("Adicionados {} pontos de fidelidade ao cliente ID: {}", 
                    loyaltyPointsEarned, order.getCustomer().getId());
            }
            
            Order savedOrder = orderRepository.save(order);
            
            log.info("Pedido entregue com sucesso. ID: {}", orderId);
            return orderMappingService.mapToResponse(savedOrder);
        } catch (IllegalStateException e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * Valida se o cliente pode usar o tipo de entrega solicitado
     */
    private void validateDeliveryType(DeliveryType deliveryType, Customer customer) {
        if (deliveryType == DeliveryType.EXPRESS && !customer.canUseExpressDelivery()) {
            throw new BusinessException("Entrega expressa disponível apenas para clientes VIP e VIP+");
        }
    }

    /**
     * Calcula taxa de entrega
     */
    private BigDecimal calculateShippingFee(Customer customer, DeliveryType deliveryType) {
        if (customer.getLoyaltyTier().hasFreeShipping()) {
            return BigDecimal.ZERO;
        }
        return SHIPPING_FEE;
    }

    /**
     * Cria itens do pedido
     */
    private List<OrderItem> createOrderItems(Order order, List<OrderItemRequest> itemRequests) {
        return itemRequests.stream()
                .map(request -> createOrderItem(order, request))
                .collect(Collectors.toList());
    }

    /**
     * Cria um item do pedido
     */
    private OrderItem createOrderItem(Order order, OrderItemRequest request) {
        MenuItem menuItem = menuItemRepository.findById(request.getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item do menu", "id", request.getMenuItemId()));

        if (!menuItem.isAvailable()) {
            throw new BusinessException("Item do menu não está disponível: " + menuItem.getName());
        }

        OrderItem orderItem = OrderItem.builder()
                .order(order)
                .menuItem(menuItem)
                .quantity(request.getQuantity())
                .unitPrice(menuItem.getPrice())
                .specialInstructions(request.getSpecialInstructions())
                .build();

        // Adiciona modificadores se especificados
        if (request.getModifierIds() != null && !request.getModifierIds().isEmpty()) {
            List<Modifier> modifiers = modifierRepository.findAllById(request.getModifierIds());
            
            // Valida se todos modificadores existem e estão disponíveis
            if (modifiers.size() != request.getModifierIds().size()) {
                throw new BusinessException("Um ou mais modificadores não foram encontrados");
            }
            
            for (Modifier modifier : modifiers) {
                if (!modifier.isAvailable()) {
                    throw new BusinessException("Modificador não está disponível: " + modifier.getName());
                }
                orderItem.addModifier(modifier);
            }
        }

        orderItem.calculateTotalPrice();
        return orderItem;
    }

    /**
     * Aplica desconto de fidelidade
     */
    private void applyLoyaltyDiscount(Order order, Customer customer) {
        if (customer.getLoyaltyTier().isDiscountApplicable(order.getSubtotal())) {
            BigDecimal discountAmount = order.getSubtotal()
                    .multiply(customer.getLoyaltyTier().getDiscount());
            order.setDiscountAmount(discountAmount);
        }
    }

    /**
     * Usa pontos de fidelidade
     */
    private void useLoyaltyPoints(Order order, Customer customer, BigDecimal pointsToUse) {
        BigDecimal usedPoints = customer.useLoyaltyPoints(pointsToUse);
        order.setLoyaltyPointsUsed(usedPoints);
        customerRepository.save(customer);
    }

    /**
     * Cria tarefa da cozinha para o pedido
     */
    private void createKitchenJob(Order order) {
        KitchenJob kitchenJob = KitchenJob.builder()
                .order(order)
                .build();

        kitchenJob.calculateEstimatedPreparationTime();
        kitchenJob.setPriorityBasedOnDeliveryType();

        kitchenJobRepository.save(kitchenJob);
        order.setKitchenJob(kitchenJob);
    }
}