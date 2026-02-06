package com.example.food_delivery.service;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.exception.ResourceNotFoundException;
import com.example.food_delivery.domain.loyalty.LoyaltyBenefits;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerTier;
import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.KitchenJobStatus;
import com.example.food_delivery.domain.model.OrderItem;
import com.example.food_delivery.domain.model.OrderItemModifier;
import com.example.food_delivery.domain.model.OrderStatus;
import com.example.food_delivery.domain.model.PaymentMethod;
import com.example.food_delivery.domain.model.RestaurantOrder;
import com.example.food_delivery.domain.repository.KitchenJobRepository;
import com.example.food_delivery.domain.repository.RestaurantOrderRepository;
import com.example.food_delivery.service.dto.OrderCreationCommand;
import com.example.food_delivery.service.dto.OrderItemCommand;
import com.example.food_delivery.service.dto.OrderItemModifierCommand;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class OrderService {

    private final RestaurantOrderRepository orderRepository;
    private final KitchenJobRepository kitchenJobRepository;
    private final CustomerService customerService;
    private final LoyaltyEngine loyaltyEngine;

    public OrderService(RestaurantOrderRepository orderRepository,
                        KitchenJobRepository kitchenJobRepository,
                        CustomerService customerService,
                        LoyaltyEngine loyaltyEngine) {
        this.orderRepository = orderRepository;
        this.kitchenJobRepository = kitchenJobRepository;
        this.customerService = customerService;
        this.loyaltyEngine = loyaltyEngine;
    }

    public RestaurantOrder create(OrderCreationCommand command) {
        if (command.items() == null || command.items().isEmpty()) {
            throw new BusinessException("Order must contain at least one item");
        }

        Customer customer = customerService.getById(command.customerId());
        validateDeliveryType(command.deliveryType(), customer.getTier());

        RestaurantOrder order = new RestaurantOrder(customer, command.deliveryType(), command.paymentMethod());

        List<OrderItem> items = buildItems(order, command.items());
        order.setItems(items);

        BigDecimal itemsTotal = calculateItemsTotal(items);
        BigDecimal modifiersTotal = calculateModifiersTotal(items);

        ensureSufficientPoints(customer, command.pointsToRedeem());
        LoyaltyBenefits benefits = loyaltyEngine.calculate(customer, itemsTotal, modifiersTotal, command.pointsToRedeem());

        applyLoyaltyAdjustments(customer, benefits);

        BigDecimal totalValue = itemsTotal
                .add(modifiersTotal)
                .add(benefits.deliveryFee())
                .subtract(benefits.totalDiscount())
                .max(BigDecimal.ZERO);

        order.setPricing(itemsTotal,
                modifiersTotal,
                benefits.loyaltyDiscountValue(),
                benefits.pointsDiscountValue(),
                benefits.deliveryFee(),
                totalValue,
                benefits.pointsRedeemed(),
                benefits.pointsEarned());

        KitchenJob job = new KitchenJob(order);
        order.setKitchenJob(job);

        RestaurantOrder savedOrder = orderRepository.save(order);
        kitchenJobRepository.save(job);
        customerService.persist(customer);
        return savedOrder;
    }

    public RestaurantOrder findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + id));
    }

    public List<RestaurantOrder> listAll() {
        return orderRepository.findAll();
    }

    public RestaurantOrder dispatch(Long orderId) {
        RestaurantOrder order = findById(orderId);
        if (order.getStatus() != OrderStatus.CRIADO) {
            throw new BusinessException("Only newly created orders can be dispatched");
        }
        KitchenJob job = order.getKitchenJob();
        if (job == null || job.getStatus() != KitchenJobStatus.PRONTO) {
            throw new BusinessException("Order can only be dispatched when the kitchen job is PRONTO");
        }
        order.markDispatched();
        return orderRepository.save(order);
    }

    public RestaurantOrder deliver(Long orderId) {
        RestaurantOrder order = findById(orderId);
        if (order.getStatus() != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new BusinessException("Order must be dispatched before marking as delivered");
        }
        if (order.getPaymentMethod() != PaymentMethod.CASH) {
            throw new BusinessException("Only CASH payments can be confirmed on delivery");
        }
        order.markDelivered();
        order.getCustomer().addPoints(order.getLoyaltyPointsEarned());
        customerService.persist(order.getCustomer());
        return orderRepository.save(order);
    }

    private void validateDeliveryType(DeliveryType deliveryType, CustomerTier tier) {
        if (deliveryType == DeliveryType.EXPRESS
                && !(tier == CustomerTier.VIP || tier == CustomerTier.VIP_PLUS)) {
            throw new BusinessException("Express delivery is available only for VIP and VIP+ customers");
        }
    }

    private List<OrderItem> buildItems(RestaurantOrder order, List<OrderItemCommand> itemCommands) {
        return itemCommands.stream().map(itemCommand -> {
            if (itemCommand.quantity() <= 0) {
                throw new BusinessException("Item quantity must be at least 1");
            }
            OrderItem item = new OrderItem(order, itemCommand.name(), itemCommand.unitPrice(), itemCommand.quantity());
            List<OrderItemModifier> modifiers = toModifiers(itemCommand.modifiers());
            item.setModifiers(modifiers);

            BigDecimal baseTotal = itemCommand.unitPrice().multiply(BigDecimal.valueOf(itemCommand.quantity()));
            BigDecimal modifiersTotal = modifiers.stream()
                    .map(OrderItemModifier::getPriceAdjustment)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .multiply(BigDecimal.valueOf(itemCommand.quantity()));
            BigDecimal total = baseTotal.add(modifiersTotal);
            item.updateTotals(modifiersTotal, total);
            return item;
        }).collect(Collectors.toCollection(ArrayList::new));
    }

    private List<OrderItemModifier> toModifiers(List<OrderItemModifierCommand> modifiers) {
        if (modifiers == null || modifiers.isEmpty()) {
            return List.of();
        }
        return modifiers.stream()
                .map(modifier -> new OrderItemModifier(modifier.name(), modifier.priceAdjustment()))
                .collect(Collectors.toList());
    }

    private BigDecimal calculateItemsTotal(List<OrderItem> items) {
        return items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateModifiersTotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::getModifiersTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void ensureSufficientPoints(Customer customer, int pointsToRedeem) {
        if (pointsToRedeem < 0) {
            throw new BusinessException("Points to redeem cannot be negative");
        }
        if (pointsToRedeem > customer.getLoyaltyPoints()) {
            throw new BusinessException("Customer does not have enough loyalty points");
        }
    }

    private void applyLoyaltyAdjustments(Customer customer, LoyaltyBenefits benefits) {
        if (benefits.pointsRedeemed() > 0) {
            customer.redeemPoints(benefits.pointsRedeemed());
        }
    }
}
