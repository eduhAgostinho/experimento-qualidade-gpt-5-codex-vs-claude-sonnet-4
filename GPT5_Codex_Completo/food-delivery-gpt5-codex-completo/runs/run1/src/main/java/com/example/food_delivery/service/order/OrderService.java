package com.example.food_delivery.service.order;

import com.example.food_delivery.domain.customer.Customer;
import com.example.food_delivery.domain.customer.CustomerRepository;
import com.example.food_delivery.domain.kitchen.KitchenJob;
import com.example.food_delivery.domain.kitchen.KitchenJobStatus;
import com.example.food_delivery.domain.order.CustomerOrder;
import com.example.food_delivery.domain.order.CustomerOrderRepository;
import com.example.food_delivery.domain.order.DeliveryType;
import com.example.food_delivery.domain.order.OrderItem;
import com.example.food_delivery.domain.order.OrderItemModifier;
import com.example.food_delivery.domain.order.OrderStatus;
import com.example.food_delivery.domain.order.PaymentMethod;
import com.example.food_delivery.domain.order.PaymentStatus;
import com.example.food_delivery.service.loyalty.LoyaltyBenefit;
import com.example.food_delivery.service.loyalty.LoyaltyBenefitService;
import com.example.food_delivery.shared.exception.BusinessException;
import com.example.food_delivery.shared.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {

    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository orderRepository;
    private final LoyaltyBenefitService loyaltyBenefitService;

    public OrderService(CustomerRepository customerRepository,
                        CustomerOrderRepository orderRepository,
                        LoyaltyBenefitService loyaltyBenefitService) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.loyaltyBenefitService = loyaltyBenefitService;
    }

    public CustomerOrder createOrder(OrderCreationCommand command) {
        if (command.items().isEmpty()) {
            throw new BusinessException("Order must have at least one item");
        }
        Customer customer = customerRepository.findById(command.customerId())
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (command.deliveryType() == DeliveryType.EXPRESS && !customer.getLoyaltyTier().allowsExpressDelivery()) {
            throw new BusinessException("Express delivery is only available for VIP tiers");
        }
        if (command.pointsToRedeem() < 0) {
            throw new BusinessException("Points to redeem cannot be negative");
        }

        CustomerOrder order = new CustomerOrder(customer, command.deliveryType());
        order.setPaymentMethod(command.paymentMethod());

        command.items().forEach(itemCommand -> {
            OrderItem item = new OrderItem(itemCommand.name(), itemCommand.unitPrice(), itemCommand.quantity());
            itemCommand.modifiers().forEach(modifierCommand -> {
                OrderItemModifier modifier = new OrderItemModifier(modifierCommand.name(), modifierCommand.priceImpact());
                item.addModifier(modifier);
            });
            order.addItem(item);
        });

        BigDecimal subtotal = calculateSubtotal(order);
        LoyaltyBenefit loyaltyBenefit = loyaltyBenefitService.evaluate(customer.getLoyaltyTier(),
            subtotal,
            customer.getLoyaltyPoints(),
            command.pointsToRedeem());

        BigDecimal subtotalAfterDiscount = subtotal.subtract(loyaltyBenefit.subtotalDiscount());
        if (subtotalAfterDiscount.compareTo(BigDecimal.ZERO) < 0) {
            subtotalAfterDiscount = BigDecimal.ZERO;
        }
        BigDecimal totalBeforePoints = subtotalAfterDiscount.add(loyaltyBenefit.deliveryFee());
        BigDecimal total = totalBeforePoints.subtract(loyaltyBenefit.pointsDiscount());
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        if (loyaltyBenefit.pointsToRedeem() > 0) {
            try {
                customer.redeemPoints(loyaltyBenefit.pointsToRedeem());
            } catch (IllegalArgumentException ex) {
                throw new BusinessException(ex.getMessage());
            }
        }

        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setDiscount(loyaltyBenefit.subtotalDiscount().add(loyaltyBenefit.pointsDiscount()).setScale(2, RoundingMode.HALF_UP));
        order.setDeliveryFee(loyaltyBenefit.deliveryFee().setScale(2, RoundingMode.HALF_UP));
        order.setTotal(total);
        order.setPointsUsed(loyaltyBenefit.pointsToRedeem());
        order.setPointsEarned(0);

        KitchenJob kitchenJob = new KitchenJob(order);
        order.setKitchenJob(kitchenJob);

    return orderRepository.save(order);
    }

    public CustomerOrder getOrder(UUID id) {
        return orderRepository.findDetailedById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    public CustomerOrder dispatch(UUID orderId) {
        CustomerOrder order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.CRIADO) {
            throw new BusinessException("Only newly created orders can be dispatched");
        }
        KitchenJob kitchenJob = order.getKitchenJob();
        if (kitchenJob == null || kitchenJob.getStatus() != KitchenJobStatus.PRONTO) {
            throw new BusinessException("Order can only be dispatched when the kitchen job is PRONTO");
        }
        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);
        return orderRepository.save(order);
    }

    public CustomerOrder deliver(UUID orderId) {
        CustomerOrder order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new BusinessException("Only dispatched orders can be delivered");
        }
        order.setStatus(OrderStatus.ENTREGUE);
        order.setPaymentStatus(PaymentStatus.CONFIRMED);
        int pointsEarned = order.getTotal()
            .divideToIntegralValue(BigDecimal.TEN)
            .intValue();
        if (pointsEarned > 0) {
            order.getCustomer().addPoints(pointsEarned);
        }
        order.setPointsEarned(pointsEarned);
        return orderRepository.save(order);
    }

    private BigDecimal calculateSubtotal(CustomerOrder order) {
        return order.getItems().stream()
            .map(OrderItem::subtotalWithModifiers)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public record OrderCreationCommand(UUID customerId,
                                       DeliveryType deliveryType,
                                       PaymentMethod paymentMethod,
                                       List<OrderItemCommand> items,
                                       int pointsToRedeem) {
    }

    public record OrderItemCommand(String name,
                                   BigDecimal unitPrice,
                                   int quantity,
                                   List<OrderItemModifierCommand> modifiers) {
    }

    public record OrderItemModifierCommand(String name, BigDecimal priceImpact) {
    }
}
