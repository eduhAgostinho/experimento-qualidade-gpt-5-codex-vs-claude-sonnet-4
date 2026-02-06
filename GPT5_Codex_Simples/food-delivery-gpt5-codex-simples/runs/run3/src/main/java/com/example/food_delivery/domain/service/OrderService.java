package com.example.food_delivery.domain.service;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.exception.ResourceNotFoundException;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.KitchenJobStatus;
import com.example.food_delivery.domain.model.LoyaltyTier;
import com.example.food_delivery.domain.model.OrderItem;
import com.example.food_delivery.domain.model.OrderStatus;
import com.example.food_delivery.domain.model.PaymentMethod;
import com.example.food_delivery.domain.model.PaymentStatus;
import com.example.food_delivery.domain.repository.CustomerOrderRepository;
import com.example.food_delivery.domain.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;

@Service
public class OrderService {

    private static final BigDecimal SHIPPING_FEE = BigDecimal.TEN;
    private static final BigDecimal VIP_DISCOUNT_THRESHOLD = BigDecimal.valueOf(30);

    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository orderRepository;

    public OrderService(CustomerRepository customerRepository, CustomerOrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public CustomerOrder createOrder(CustomerOrder order, Long customerId, int pointsToRedeem) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));

        if (order.getItems().isEmpty()) {
            throw new BusinessException("O pedido deve conter ao menos um item.");
        }

        LoyaltyTier loyaltyTier = customer.getLoyaltyTier();

        if (order.getDeliveryType() == DeliveryType.EXPRESS
                && loyaltyTier == LoyaltyTier.BASIC) {
            throw new BusinessException("Entregas expressas são permitidas apenas para clientes VIP ou VIP+.");
        }

        BigDecimal subtotal = order.getItems().stream()
                .map(OrderItem::calculateTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal loyaltyDiscount = calculateLoyaltyDiscount(loyaltyTier, subtotal);
        BigDecimal shippingFee = calculateShipping(loyaltyTier, subtotal);

        int availablePoints = customer.getLoyaltyPoints();
        if (pointsToRedeem < 0) {
            throw new BusinessException("Pontos de fidelidade para resgate não podem ser negativos.");
        }
        int maxPointsByCustomer = Math.min(pointsToRedeem, availablePoints);
        BigDecimal maxPointsByAmount = subtotal.subtract(loyaltyDiscount).max(BigDecimal.ZERO);
        int maxPointsBySubtotal = maxPointsByAmount.setScale(0, RoundingMode.DOWN).intValue();
        int pointsApplied = Math.min(maxPointsByCustomer, maxPointsBySubtotal);
        BigDecimal pointsDiscount = BigDecimal.valueOf(pointsApplied);

        BigDecimal totalBeforeShipping = subtotal
                .subtract(loyaltyDiscount)
                .subtract(pointsDiscount)
                .max(BigDecimal.ZERO);

        BigDecimal total = totalBeforeShipping.add(shippingFee).setScale(2, RoundingMode.HALF_UP);

        order.setCustomer(customer);
        order.setSubtotal(subtotal);
        order.setDiscountAmount(loyaltyDiscount.add(pointsDiscount).setScale(2, RoundingMode.HALF_UP));
        order.setShippingFee(shippingFee.setScale(2, RoundingMode.HALF_UP));
        order.setTotalAmount(total);
        order.setLoyaltyPointsRedeemed(pointsApplied);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setStatus(OrderStatus.CRIADO);

        customer.redeemPoints(pointsApplied);

        KitchenJob job = new KitchenJob();
        job.setStatus(KitchenJobStatus.NA_FILA);
        order.attachKitchenJob(job);

        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() <= 0) {
                throw new BusinessException("A quantidade de cada item deve ser maior que zero.");
            }
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Preço unitário inválido para o item " + item.getName());
            }
        }

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public CustomerOrder getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
    }

    @Transactional
    public CustomerOrder markAsDispatched(Long orderId) {
        CustomerOrder order = getOrder(orderId);

        if (order.getStatus() != OrderStatus.CRIADO) {
            throw new BusinessException("Apenas pedidos no status CRIADO podem ser despachados.");
        }

        if (order.getKitchenJob() == null || order.getKitchenJob().getStatus() != KitchenJobStatus.PRONTO) {
            throw new BusinessException("O pedido só pode sair para entrega quando a cozinha marcar a tarefa como PRONTO.");
        }

        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);
        order.setDispatchedAt(OffsetDateTime.now());
        return orderRepository.save(order);
    }

    @Transactional
    public CustomerOrder markAsDelivered(Long orderId) {
        CustomerOrder order = getOrder(orderId);

        if (order.getStatus() != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new BusinessException("Apenas pedidos que saíram para entrega podem ser marcados como entregues.");
        }

        order.setStatus(OrderStatus.ENTREGUE);
        order.setDeliveredAt(OffsetDateTime.now());
        order.setPaymentStatus(PaymentStatus.CONFIRMED);

        Customer customer = order.getCustomer();
        int pointsEarned = order.getTotalAmount()
                .divide(BigDecimal.TEN, 0, RoundingMode.DOWN)
                .intValue();
        customer.addLoyaltyPoints(pointsEarned);

    return orderRepository.save(order);
    }

    private BigDecimal calculateLoyaltyDiscount(LoyaltyTier tier, BigDecimal subtotal) {
        if (tier == LoyaltyTier.VIP && subtotal.compareTo(VIP_DISCOUNT_THRESHOLD) >= 0) {
            return subtotal.multiply(BigDecimal.valueOf(0.05)).setScale(2, RoundingMode.HALF_UP);
        }
        if (tier == LoyaltyTier.VIP_PLUS) {
            return subtotal.multiply(BigDecimal.valueOf(0.10)).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateShipping(LoyaltyTier tier, BigDecimal subtotal) {
        if (tier == LoyaltyTier.VIP_PLUS) {
            return BigDecimal.ZERO;
        }
        if (tier == LoyaltyTier.VIP && subtotal.compareTo(VIP_DISCOUNT_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        return SHIPPING_FEE;
    }
}
