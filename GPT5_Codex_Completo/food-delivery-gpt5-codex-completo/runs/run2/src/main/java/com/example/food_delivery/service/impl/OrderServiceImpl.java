package com.example.food_delivery.service.impl;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.domain.enums.PaymentMethod;
import com.example.food_delivery.domain.enums.PaymentStatus;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.OrderItem;
import com.example.food_delivery.domain.model.OrderItemModifier;
import com.example.food_delivery.domain.model.Payment;
import com.example.food_delivery.domain.repository.CustomerOrderRepository;
import com.example.food_delivery.domain.repository.CustomerRepository;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.NotFoundException;
import com.example.food_delivery.service.OrderService;
import com.example.food_delivery.service.command.OrderCreationCommand;
import com.example.food_delivery.service.command.OrderItemCommand;
import com.example.food_delivery.service.command.OrderItemModifierCommand;
import com.example.food_delivery.service.loyalty.LoyaltyBenefit;
import com.example.food_delivery.service.loyalty.LoyaltyBenefitResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private static final BigDecimal SHIPPING_FEE = BigDecimal.valueOf(10);

    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository orderRepository;
    private final LoyaltyBenefitResolver loyaltyBenefitResolver;
    private final Clock clock;

    @Override
    public CustomerOrder createOrder(OrderCreationCommand command) {
        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado"));

        if (command.items() == null || command.items().isEmpty()) {
            throw new BusinessException("O pedido deve conter pelo menos um item");
        }

        validateDeliveryType(command.deliveryType(), customer);
        int pointsToRedeem = validatePointsUsage(command.pointsToRedeem(), customer);

        List<OrderItem> items = buildItems(command.items());
        BigDecimal subtotal = calculateSubtotal(items);
        BigDecimal pointsValue = BigDecimal.valueOf(pointsToRedeem);
        if (pointsValue.compareTo(subtotal) > 0) {
            throw new BusinessException("Quantidade de pontos excede o valor do pedido");
        }
        BigDecimal subtotalAfterPoints = subtotal.subtract(pointsValue);

        LoyaltyBenefit benefit = loyaltyBenefitResolver.resolve(customer.getLoyaltyTier(), subtotalAfterPoints);
        BigDecimal loyaltyDiscount = benefit.discountAmount();
        BigDecimal shipping = benefit.freeShipping() ? BigDecimal.ZERO : SHIPPING_FEE;

        BigDecimal total = subtotalAfterPoints.subtract(loyaltyDiscount).add(shipping)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        CustomerOrder order = CustomerOrder.builder()
                .customer(customer)
                .status(OrderStatus.CRIADO)
                .deliveryType(command.deliveryType())
                .subtotal(subtotal.setScale(2, RoundingMode.HALF_UP))
                .shippingFee(shipping)
                .loyaltyDiscount(loyaltyDiscount.setScale(2, RoundingMode.HALF_UP))
                .total(total)
                .pointsRedeemed(pointsToRedeem)
                .pointsEarned(0)
                .build();
        items.forEach(order::addItem);

        KitchenJob kitchenJob = KitchenJob.builder()
                .status(KitchenJobStatus.NA_FILA)
                .createdAt(OffsetDateTime.now(clock))
                .build();
        order.setKitchenJob(kitchenJob);

        Payment payment = Payment.builder()
                .method(command.paymentMethod())
                .status(command.paymentMethod() == PaymentMethod.CASH ? PaymentStatus.PENDING : PaymentStatus.PAID)
                .amount(total)
                .build();
        order.setPayment(payment);

        if (pointsToRedeem > 0) {
            customer.redeemPoints(pointsToRedeem);
            customerRepository.save(customer);
        }

        return orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerOrder findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
    }

    @Override
    public CustomerOrder dispatchOrder(Long orderId) {
        CustomerOrder order = findOrder(orderId);
        if (order.getStatus() != OrderStatus.CRIADO) {
            throw new BusinessException("Somente pedidos com status CRIADO podem sair para entrega");
        }
        if (order.getKitchenJob() == null || order.getKitchenJob().getStatus() != KitchenJobStatus.PRONTO) {
            throw new BusinessException("Pedido só pode sair para entrega quando a cozinha marcar como PRONTO");
        }
        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);
        order.setDispatchedAt(OffsetDateTime.now(clock));
        return orderRepository.save(order);
    }

    @Override
    public CustomerOrder deliverOrder(Long orderId) {
        CustomerOrder order = findOrder(orderId);
        if (order.getStatus() != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new BusinessException("Somente pedidos que saíram para entrega podem ser marcados como ENTREGUE");
        }
        if (order.getKitchenJob() == null || order.getKitchenJob().getStatus() != KitchenJobStatus.PRONTO) {
            throw new BusinessException("Pedido só pode ser entregue quando a cozinha marcar como PRONTO");
        }

        Payment payment = order.getPayment();
        if (payment == null) {
            throw new BusinessException("Pedido não possui informação de pagamento");
        }
        if (payment.getMethod() == PaymentMethod.CASH && payment.getStatus() != PaymentStatus.PAID) {
            payment.markPaid();
        }

        Customer customer = order.getCustomer();
        int pointsEarned = order.getTotal().divideToIntegralValue(BigDecimal.TEN).intValue();
        order.setPointsEarned(pointsEarned);
        customer.addPoints(pointsEarned);
        customerRepository.save(customer);

        order.setStatus(OrderStatus.ENTREGUE);
        order.setDeliveredAt(OffsetDateTime.now(clock));
        return orderRepository.save(order);
    }

    private void validateDeliveryType(DeliveryType deliveryType, Customer customer) {
        if (deliveryType == DeliveryType.EXPRESS && !customer.isVip()) {
            throw new BusinessException("A entrega EXPRESS está disponível apenas para clientes VIP");
        }
    }

    private int validatePointsUsage(int requestedPoints, Customer customer) {
        if (requestedPoints < 0) {
            throw new BusinessException("Pontos para resgate não podem ser negativos");
        }
        if (requestedPoints == 0) {
            return 0;
        }
        if (requestedPoints > customer.getLoyaltyPoints()) {
            throw new BusinessException("Cliente não possui pontos suficientes");
        }
        return requestedPoints;
    }

    private BigDecimal calculateSubtotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::calculateTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<OrderItem> buildItems(List<OrderItemCommand> itemCommands) {
        return itemCommands.stream()
                .map(this::mapItem)
                .toList();
    }

    private OrderItem mapItem(OrderItemCommand command) {
        if (command.quantity() <= 0) {
            throw new BusinessException("Quantidade do item deve ser maior que zero");
        }
        if (command.unitPrice() == null || command.unitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Preço do item deve ser maior que zero");
        }

        OrderItem item = OrderItem.builder()
                .itemName(command.itemName())
                .unitPrice(command.unitPrice())
                .quantity(command.quantity())
                .build();

        if (command.modifiers() != null) {
            command.modifiers().stream()
                    .map(this::mapModifier)
                    .forEach(item::addModifier);
        }

        return item;
    }

    private OrderItemModifier mapModifier(OrderItemModifierCommand command) {
        BigDecimal priceDelta = command.priceDelta() == null ? BigDecimal.ZERO : command.priceDelta();
        return OrderItemModifier.builder()
                .description(command.description())
                .priceDelta(priceDelta)
                .build();
    }
}
