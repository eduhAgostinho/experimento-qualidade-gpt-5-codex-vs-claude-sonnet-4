package com.example.fooddelivery.domain.service;

import com.example.fooddelivery.api.dto.request.OrderCreateRequest;
import com.example.fooddelivery.api.dto.request.OrderItemModifierRequest;
import com.example.fooddelivery.api.dto.request.OrderItemRequest;
import com.example.fooddelivery.api.dto.response.OrderResponse;
import com.example.fooddelivery.api.mapper.OrderMapper;
import com.example.fooddelivery.domain.model.Customer;
import com.example.fooddelivery.domain.model.KitchenJob;
import com.example.fooddelivery.domain.model.Order;
import com.example.fooddelivery.domain.model.OrderItem;
import com.example.fooddelivery.domain.model.OrderItemModifier;
import com.example.fooddelivery.domain.model.Payment;
import com.example.fooddelivery.domain.model.enumtype.DeliveryType;
import com.example.fooddelivery.domain.model.enumtype.KitchenJobStatus;
import com.example.fooddelivery.domain.model.enumtype.LoyaltyTier;
import com.example.fooddelivery.domain.model.enumtype.OrderStatus;
import com.example.fooddelivery.domain.model.enumtype.PaymentMethod;
import com.example.fooddelivery.domain.model.enumtype.PaymentStatus;
import com.example.fooddelivery.domain.repository.OrderRepository;
import com.example.fooddelivery.domain.service.exception.BusinessException;
import com.example.fooddelivery.domain.service.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final BigDecimal TEN = new BigDecimal("10.00");
    private static final BigDecimal THIRTY = new BigDecimal("30.00");

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, CustomerService customerService, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public OrderResponse create(@Valid OrderCreateRequest request) {
        Customer customer = customerService.fetchEntity(request.customerId());
        validateDeliveryType(customer, request.deliveryType());

        Order order = buildOrderFromRequest(request, customer);
        Order saved = orderRepository.save(order);

        int pointsToRedeem = request.loyaltyPointsToRedeem() != null ? request.loyaltyPointsToRedeem() : 0;
        if (pointsToRedeem > 0) {
            customer.setLoyaltyPoints(customer.getLoyaltyPoints() - pointsToRedeem);
            customerService.update(customer);
        }

        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return orderMapper.toResponse(fetchEntity(id));
    }

    @Transactional
    public OrderResponse dispatch(Long id) {
        Order order = fetchEntity(id);
        if (order.getStatus() != OrderStatus.CRIADO) {
            throw new BusinessException("Pedido não pode ser enviado para entrega neste status");
        }
        if (order.getKitchenJob() == null || order.getKitchenJob().getStatus() != KitchenJobStatus.PRONTO) {
            throw new BusinessException("Pedido só pode sair para entrega quando a cozinha finalizar o preparo");
        }
        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);
        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    @Transactional
    public OrderResponse deliver(Long id) {
        Order order = fetchEntity(id);
        if (order.getStatus() != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new BusinessException("Pedido precisa estar 'SAIU_PARA_ENTREGA' para ser entregue");
        }
        order.setStatus(OrderStatus.ENTREGUE);
        int earnedPoints = calculateEarnedPoints(order.getTotal());
        order.setLoyaltyPointsEarned(earnedPoints);

        Payment payment = order.getPayment();
        if (payment == null) {
            payment = Payment.builder()
                    .method(PaymentMethod.CASH)
                    .status(PaymentStatus.PAID)
                    .amount(order.getTotal())
                    .build();
            order.setPayment(payment);
        } else {
            payment.setStatus(PaymentStatus.PAID);
            payment.setMethod(PaymentMethod.CASH);
            payment.setAmount(order.getTotal());
        }

        Customer customer = order.getCustomer();
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + earnedPoints);
        customerService.update(customer);

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listAll() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Order fetchEntity(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
    }

    private void validateDeliveryType(Customer customer, DeliveryType deliveryType) {
        if (deliveryType == DeliveryType.EXPRESS && customer.getLoyaltyTier() == LoyaltyTier.STANDARD) {
            throw new BusinessException("Entrega EXPRESS disponível apenas para clientes VIP ou VIP+");
        }
    }

    private Order buildOrderFromRequest(OrderCreateRequest request, Customer customer) {
        List<OrderItemRequest> itemRequests = request.items();
        if (itemRequests == null || itemRequests.isEmpty()) {
            throw new BusinessException("Pedido deve conter ao menos um item");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal modifiersTotal = BigDecimal.ZERO;
        Order order = Order.builder()
                .customer(customer)
                .status(OrderStatus.CRIADO)
                .deliveryType(request.deliveryType())
                .subtotal(BigDecimal.ZERO)
                .modifiersTotal(BigDecimal.ZERO)
                .shippingFee(BigDecimal.ZERO)
                .discount(BigDecimal.ZERO)
                .total(BigDecimal.ZERO)
                .loyaltyPointsUsed(0)
                .loyaltyPointsEarned(0)
                .build();

        for (OrderItemRequest itemRequest : itemRequests) {
            OrderItem item = toOrderItem(itemRequest);
            order.addItem(item);
            subtotal = subtotal.add(itemRequest.unitPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
            modifiersTotal = modifiersTotal.add(calculateModifierTotal(itemRequest));
        }

        BigDecimal shippingFee = calculateShippingFee(customer.getLoyaltyTier());
        BigDecimal itemsTotal = subtotal.add(modifiersTotal);
        BigDecimal tierDiscount = calculateTierDiscount(customer.getLoyaltyTier(), itemsTotal);
        int pointsToRedeem = request.loyaltyPointsToRedeem() != null ? request.loyaltyPointsToRedeem() : 0;
        if (pointsToRedeem > customer.getLoyaltyPoints()) {
            throw new BusinessException("Cliente não possui pontos de fidelidade suficientes");
        }
        BigDecimal pointsDiscount = BigDecimal.valueOf(pointsToRedeem);
        BigDecimal maxRedeemable = itemsTotal.add(shippingFee).subtract(tierDiscount);
        if (pointsDiscount.compareTo(scale(maxRedeemable.max(BigDecimal.ZERO))) > 0) {
            throw new BusinessException("Pontos de fidelidade excedem o valor do pedido");
        }

        BigDecimal totalDiscount = tierDiscount.add(pointsDiscount);
        BigDecimal total = itemsTotal.add(shippingFee).subtract(totalDiscount);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        order.setSubtotal(scale(subtotal));
        order.setModifiersTotal(scale(modifiersTotal));
        order.setShippingFee(scale(shippingFee));
        order.setDiscount(scale(totalDiscount));
        order.setTotal(scale(total));
        order.setLoyaltyPointsUsed(pointsToRedeem);

        Payment payment = Payment.builder()
                .method(PaymentMethod.CASH)
                .status(PaymentStatus.PENDING)
                .amount(order.getTotal())
                .build();
        order.setPayment(payment);

        KitchenJob kitchenJob = KitchenJob.builder()
                .status(KitchenJobStatus.NA_FILA)
                .build();
        order.setKitchenJob(kitchenJob);

        return order;
    }

    private OrderItem toOrderItem(OrderItemRequest request) {
        BigDecimal modifiersSum = calculateModifierTotal(request).divide(BigDecimal.valueOf(request.quantity()), 2, RoundingMode.HALF_UP);
        BigDecimal unitTotal = request.unitPrice().add(modifiersSum);
        BigDecimal itemTotal = unitTotal.multiply(BigDecimal.valueOf(request.quantity()));

        OrderItem item = OrderItem.builder()
                .name(request.name())
                .unitPrice(scale(request.unitPrice()))
                .quantity(request.quantity())
                .itemTotal(scale(itemTotal))
                .build();

        List<OrderItemModifierRequest> modifiers = request.modifiers();
        if (modifiers != null) {
            for (OrderItemModifierRequest modifierRequest : modifiers) {
                BigDecimal price = modifierRequest.price() != null ? scale(modifierRequest.price()) : BigDecimal.ZERO;
                OrderItemModifier modifier = OrderItemModifier.builder()
                        .description(modifierRequest.description())
                        .price(price)
                        .build();
                item.addModifier(modifier);
            }
        }
        return item;
    }

    private BigDecimal calculateModifierTotal(OrderItemRequest itemRequest) {
        List<OrderItemModifierRequest> modifiers = itemRequest.modifiers();
        if (modifiers == null || modifiers.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return modifiers.stream()
                .map(modifier -> (modifier.price() != null ? modifier.price() : BigDecimal.ZERO)
                        .multiply(BigDecimal.valueOf(itemRequest.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateShippingFee(LoyaltyTier tier) {
        return switch (tier) {
            case VIP, VIP_PLUS -> BigDecimal.ZERO;
            default -> TEN;
        };
    }

    private BigDecimal calculateTierDiscount(LoyaltyTier tier, BigDecimal itemsTotal) {
        return switch (tier) {
            case VIP -> itemsTotal.compareTo(THIRTY) > 0 ? scale(itemsTotal.multiply(new BigDecimal("0.05"))) : BigDecimal.ZERO;
            case VIP_PLUS -> scale(itemsTotal.multiply(new BigDecimal("0.10")));
            default -> BigDecimal.ZERO;
        };
    }

    private int calculateEarnedPoints(BigDecimal total) {
        if (total == null) {
            return 0;
        }
        return total.divide(TEN, 0, RoundingMode.DOWN).intValue();
    }

    private BigDecimal scale(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
