package com.example.food_delivery.domain.service;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.exception.ResourceNotFoundException;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.KitchenStatus;
import com.example.food_delivery.domain.model.LoyaltyTier;
import com.example.food_delivery.domain.model.Order;
import com.example.food_delivery.domain.model.OrderStatus;
import com.example.food_delivery.domain.model.PaymentStatus;
import com.example.food_delivery.domain.repository.CustomerRepository;
import com.example.food_delivery.domain.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final BigDecimal DELIVERY_FEE = BigDecimal.valueOf(10.00);

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Order createOrder(Order order, int requestedPointsToUse) {
        if (order.getCustomer() == null || order.getCustomer().getId() == null) {
            throw new BusinessException("Pedido deve possuir um cliente associado");
        }

        Customer customer = customerRepository.findById(order.getCustomer().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));

        validateDeliveryType(order.getDeliveryType(), customer);
        prepareAssociations(order);
        computePricing(order, customer, requestedPointsToUse);

        KitchenJob kitchenJob = new KitchenJob();
        kitchenJob.setOrder(order);
        order.setKitchenJob(kitchenJob);

        Order saved = orderRepository.save(order);
        entityManager.flush();
        return saved;
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAll().stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .toList();
    }

    @Transactional
    public Order dispatchOrder(Long orderId) {
        Order order = findById(orderId);

        if (order.getStatus() != OrderStatus.CRIADO) {
            throw new BusinessException("Somente pedidos no status CRIADO podem sair para entrega");
        }

        KitchenJob kitchenJob = order.getKitchenJob();
        if (kitchenJob == null || kitchenJob.getStatus() != KitchenStatus.PRONTO) {
            throw new BusinessException("Pedido só pode sair quando o preparo estiver PRONTO");
        }

        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);
        order.touch();
        return orderRepository.save(order);
    }

    @Transactional
    public Order deliverOrder(Long orderId) {
        Order order = findById(orderId);

        if (order.getStatus() != OrderStatus.SAIU_PARA_ENTREGA) {
            throw new BusinessException("Pedido precisa estar SAIU_PARA_ENTREGA para ser entregue");
        }

        order.setStatus(OrderStatus.ENTREGUE);
        order.setPaymentStatus(PaymentStatus.CONFIRMED);

        Customer customer = order.getCustomer();
        int pointsEarned = calculatePointsEarned(order.getTotal());
        order.setPointsEarned(pointsEarned);
        customer.addPoints(pointsEarned);
        customer.touch();
        customerRepository.save(customer);

        order.touch();
        return orderRepository.save(order);
    }

    private void prepareAssociations(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new BusinessException("Pedido deve possuir ao menos um item");
        }

        order.getItems().forEach(item -> {
            item.setOrder(order);
            if (item.getModifiers() != null) {
                item.getModifiers().forEach(modifier -> modifier.setOrderItem(item));
            }
        });
    }

    private void computePricing(Order order, Customer customer, int requestedPointsToUse) {
        BigDecimal subtotal = order.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal modifiersTotal = order.getItems().stream()
                .flatMap(item -> {
                    if (item.getModifiers() == null || item.getModifiers().isEmpty()) {
                        return java.util.stream.Stream.<BigDecimal>empty();
                    }
                    return item.getModifiers().stream()
                            .map(modifier -> modifier.getPriceImpact()
                                    .multiply(BigDecimal.valueOf(item.getQuantity())));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal goodsTotal = subtotal.add(modifiersTotal);
        BigDecimal discount = calculateDiscount(customer, goodsTotal);
        BigDecimal deliveryFee = shouldApplyFreeShipping(customer) ? BigDecimal.ZERO : DELIVERY_FEE;
        BigDecimal totalBeforePoints = goodsTotal.add(deliveryFee).subtract(discount);
        if (totalBeforePoints.compareTo(BigDecimal.ZERO) < 0) {
            totalBeforePoints = BigDecimal.ZERO;
        }

        int actualPointsUsed = calculatePointsUsage(customer, requestedPointsToUse, totalBeforePoints);
        BigDecimal pointsDiscount = BigDecimal.valueOf(actualPointsUsed);
        BigDecimal finalTotal = totalBeforePoints.subtract(pointsDiscount);
        if (finalTotal.compareTo(BigDecimal.ZERO) < 0) {
            finalTotal = BigDecimal.ZERO;
        }

        order.setCustomer(customer);
        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setModifiersTotal(modifiersTotal.setScale(2, RoundingMode.HALF_UP));
        order.setDiscountTotal(discount.setScale(2, RoundingMode.HALF_UP));
        order.setDeliveryFee(deliveryFee.setScale(2, RoundingMode.HALF_UP));
        order.setTotal(finalTotal.setScale(2, RoundingMode.HALF_UP));
        order.setPointsUsed(actualPointsUsed);
        order.setPointsEarned(0);
        order.touch();

        if (actualPointsUsed > 0) {
            customer.deductPoints(actualPointsUsed);
            customer.touch();
            customerRepository.save(customer);
        }
    }

    private void validateDeliveryType(DeliveryType deliveryType, Customer customer) {
        if (deliveryType == null) {
            throw new BusinessException("Tipo de entrega é obrigatório");
        }
        if (deliveryType == DeliveryType.EXPRESS) {
            if (customer.getLoyaltyTier() == LoyaltyTier.REGULAR) {
                throw new BusinessException("Entrega EXPRESS disponível apenas para clientes VIP ou VIP+");
            }
        }
    }

    private boolean shouldApplyFreeShipping(Customer customer) {
        LoyaltyTier tier = customer.getLoyaltyTier();
        return tier == LoyaltyTier.VIP || tier == LoyaltyTier.VIP_PLUS;
    }

    private BigDecimal calculateDiscount(Customer customer, BigDecimal goodsTotal) {
        LoyaltyTier tier = customer.getLoyaltyTier();
        if (tier == LoyaltyTier.VIP_PLUS) {
            return goodsTotal.multiply(BigDecimal.valueOf(0.10)).setScale(2, RoundingMode.HALF_UP);
        }
        if (tier == LoyaltyTier.VIP && goodsTotal.compareTo(BigDecimal.valueOf(30)) >= 0) {
            return goodsTotal.multiply(BigDecimal.valueOf(0.05)).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private int calculatePointsUsage(Customer customer, int requestedPointsToUse, BigDecimal totalBeforePoints) {
        int availablePoints = customer.getLoyaltyPoints();
        int allowedByTotal = totalBeforePoints.setScale(0, RoundingMode.FLOOR).intValue();
        int actualPoints = Math.max(0, Math.min(Math.min(requestedPointsToUse, availablePoints), allowedByTotal));
        return actualPoints;
    }

    private int calculatePointsEarned(BigDecimal total) {
        return total.divide(BigDecimal.TEN, 0, RoundingMode.FLOOR).intValue();
    }
}
