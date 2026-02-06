package com.example.food_delivery.service;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.domain.enums.PaymentMethod;
import com.example.food_delivery.domain.enums.PaymentStatus;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.domain.repository.CustomerRepository;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.service.command.OrderCreationCommand;
import com.example.food_delivery.service.command.OrderItemCommand;
import com.example.food_delivery.service.command.OrderItemModifierCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
class OrderServiceImplTest {

    @Autowired
    private OrderService orderService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private KitchenJobService kitchenJobService;
    @Autowired
    private CustomerRepository customerRepository;

    @MockBean
    private Clock clock;

    @BeforeEach
    void configureClock() {
        Instant base = Instant.parse("2024-01-01T10:00:00Z");
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
        when(clock.instant()).thenReturn(
                base,
                base.plusSeconds(60),
                base.plusSeconds(120),
                base.plusSeconds(180),
                base.plusSeconds(240),
                base.plusSeconds(300)
        );
    }

    @Test
    void shouldCreateOrderForRegularCustomerWithShipping() {
        Customer customer = createCustomer("Carla", LoyaltyTier.REGULAR, 0);
        OrderCreationCommand command = new OrderCreationCommand(
                customer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CARD,
                0,
                List.of(new OrderItemCommand(
                        "Hambúrguer",
                        BigDecimal.valueOf(30.00),
                        1,
                        List.of(new OrderItemModifierCommand("Extra queijo", BigDecimal.valueOf(2.00)))
                ))
        );

        CustomerOrder order = orderService.createOrder(command);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CRIADO);
        assertThat(order.getSubtotal()).isEqualByComparingTo("32.00");
        assertThat(order.getShippingFee()).isEqualByComparingTo("10.00");
        assertThat(order.getTotal()).isEqualByComparingTo("42.00");
        assertThat(order.getPayment().getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(order.getKitchenJob().getStatus()).isEqualTo(com.example.food_delivery.domain.enums.KitchenJobStatus.NA_FILA);
    }

    @Test
    void shouldApplyVipBenefitsAndRedeemPoints() {
        Customer customer = createCustomer("Davi", LoyaltyTier.VIP, 50);
        OrderCreationCommand command = new OrderCreationCommand(
                customer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CARD,
                10,
                List.of(new OrderItemCommand(
                        "Combo",
                        BigDecimal.valueOf(20.00),
                        2,
                        List.of()
                ))
        );

        CustomerOrder order = orderService.createOrder(command);

        assertThat(order.getShippingFee()).isEqualByComparingTo("0.00");
        assertThat(order.getLoyaltyDiscount()).isEqualByComparingTo("1.50");
        assertThat(order.getTotal()).isEqualByComparingTo("28.50");
        Customer updated = customerRepository.findById(customer.getId()).orElseThrow();
        assertThat(updated.getLoyaltyPoints()).isEqualTo(40);
    }

    @Test
    void shouldRejectExpressDeliveryForNonVipCustomer() {
        Customer customer = createCustomer("Erica", LoyaltyTier.REGULAR, 0);
        OrderCreationCommand command = new OrderCreationCommand(
                customer.getId(),
                DeliveryType.EXPRESS,
                PaymentMethod.CARD,
                0,
                List.of(new OrderItemCommand(
                        "Pizza",
                        BigDecimal.valueOf(40.00),
                        1,
                        List.of()
                ))
        );

        assertThrows(BusinessException.class, () -> orderService.createOrder(command));
    }

    @Test
    void shouldDispatchOrderWhenKitchenJobIsReady() {
        Customer customer = createCustomer("Fernanda", LoyaltyTier.VIP, 0);
        CustomerOrder order = orderService.createOrder(new OrderCreationCommand(
                customer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CARD,
                0,
                List.of(new OrderItemCommand("Wrap", BigDecimal.valueOf(15.00), 2, List.of()))
        ));

        kitchenJobService.startJob(order.getKitchenJob().getId());
        kitchenJobService.finishJob(order.getKitchenJob().getId());

        CustomerOrder dispatched = orderService.dispatchOrder(order.getId());
        assertThat(dispatched.getStatus()).isEqualTo(OrderStatus.SAIU_PARA_ENTREGA);
        assertThat(dispatched.getDispatchedAt()).isNotNull();
    }

    @Test
    void shouldDeliverOrderConfirmCashPaymentAndAwardPoints() {
        Customer customer = createCustomer("Guilherme", LoyaltyTier.REGULAR, 5);
        CustomerOrder order = orderService.createOrder(new OrderCreationCommand(
                customer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CASH,
                0,
                List.of(new OrderItemCommand("Prato Executivo", BigDecimal.valueOf(25.00), 2, List.of()))
        ));

        kitchenJobService.startJob(order.getKitchenJob().getId());
        kitchenJobService.finishJob(order.getKitchenJob().getId());
        orderService.dispatchOrder(order.getId());

        CustomerOrder delivered = orderService.deliverOrder(order.getId());

        assertThat(delivered.getStatus()).isEqualTo(OrderStatus.ENTREGUE);
        assertThat(delivered.getPayment().getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(delivered.getDeliveredAt()).isNotNull();
        Customer updated = customerRepository.findById(customer.getId()).orElseThrow();
        assertThat(updated.getLoyaltyPoints()).isGreaterThan(5);
    }

    @Test
    void shouldNotDeliverOrderThatWasNotDispatched() {
        Customer customer = createCustomer("Helena", LoyaltyTier.REGULAR, 0);
        CustomerOrder order = orderService.createOrder(new OrderCreationCommand(
                customer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CARD,
                0,
                List.of(new OrderItemCommand("Salada", BigDecimal.valueOf(18.00), 1, List.of()))
        ));

        assertThrows(BusinessException.class, () -> orderService.deliverOrder(order.getId()));
    }

    @Test
    void shouldRejectRedeemingMorePointsThanAvailable() {
        Customer customer = createCustomer("Igor", LoyaltyTier.VIP_PLUS, 5);
        OrderCreationCommand command = new OrderCreationCommand(
                customer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CARD,
                10,
                List.of(new OrderItemCommand("Sushi", BigDecimal.valueOf(50.00), 1, List.of()))
        );

        assertThrows(BusinessException.class, () -> orderService.createOrder(command));
    }

    private Customer createCustomer(String name, LoyaltyTier tier, int initialPoints) {
        Customer customer = Customer.builder()
                .name(name)
                .email(name.toLowerCase() + "@example.com")
                .loyaltyTier(tier)
                .build();
        Customer saved = customerService.createCustomer(customer);
        if (initialPoints > 0) {
            saved.addPoints(initialPoints);
            customerRepository.save(saved);
        }
        return saved;
    }
}
