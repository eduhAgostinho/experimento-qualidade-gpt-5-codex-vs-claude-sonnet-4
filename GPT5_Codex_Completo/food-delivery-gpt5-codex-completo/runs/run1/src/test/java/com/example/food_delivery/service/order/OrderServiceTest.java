package com.example.food_delivery.service.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.food_delivery.domain.customer.Customer;
import com.example.food_delivery.domain.customer.CustomerRepository;
import com.example.food_delivery.domain.customer.LoyaltyTier;
import com.example.food_delivery.domain.kitchen.KitchenJob;
import com.example.food_delivery.domain.order.CustomerOrder;
import com.example.food_delivery.domain.order.DeliveryType;
import com.example.food_delivery.domain.order.OrderStatus;
import com.example.food_delivery.domain.order.PaymentMethod;
import com.example.food_delivery.domain.order.PaymentStatus;
import com.example.food_delivery.service.kitchen.KitchenService;
import com.example.food_delivery.service.order.OrderService.OrderCreationCommand;
import com.example.food_delivery.service.order.OrderService.OrderItemCommand;
import com.example.food_delivery.service.order.OrderService.OrderItemModifierCommand;
import com.example.food_delivery.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private KitchenService kitchenService;

    @Autowired
    private CustomerRepository customerRepository;

    private Customer standardCustomer;
    private Customer vipCustomer;

    @BeforeEach
    void setUp() {
        standardCustomer = customerRepository.save(new Customer("Alice", uniqueEmail(), uniquePhone()));
        vipCustomer = customerRepository.save(new Customer("Bob", uniqueEmail(), uniquePhone()));
        vipCustomer.setLoyaltyTier(LoyaltyTier.VIP);
        vipCustomer = customerRepository.save(vipCustomer);
    }

    @Test
    void shouldCreateOrderWithDeliveryFeeForStandardCustomer() {
        OrderCreationCommand command = new OrderCreationCommand(
            standardCustomer.getId(),
            DeliveryType.NORMAL,
            PaymentMethod.CASH,
            List.of(
                new OrderItemCommand("Burger", new BigDecimal("20.00"), 1, List.of()),
                new OrderItemCommand("Fries", new BigDecimal("5.00"), 2, List.of())
            ),
            0
        );

        CustomerOrder order = orderService.createOrder(command);

        assertThat(order.getSubtotal()).isEqualByComparingTo("30.00");
        assertThat(order.getDeliveryFee()).isEqualByComparingTo("10.00");
        assertThat(order.getDiscount()).isEqualByComparingTo("0.00");
        assertThat(order.getTotal()).isEqualByComparingTo("40.00");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CRIADO);
        assertThat(order.getKitchenJob()).isNotNull();
        assertThat(order.getKitchenJob().getStatus()).isEqualTo(com.example.food_delivery.domain.kitchen.KitchenJobStatus.NA_FILA);
    }

    @Test
    void shouldApplyVipDiscountAndFreeShipping() {
        OrderCreationCommand command = new OrderCreationCommand(
            vipCustomer.getId(),
            DeliveryType.NORMAL,
            PaymentMethod.CASH,
            List.of(
                new OrderItemCommand("Steak", new BigDecimal("25.00"), 1, List.of()),
                new OrderItemCommand("Wine", new BigDecimal("20.00"), 1, List.of())
            ),
            0
        );

        CustomerOrder order = orderService.createOrder(command);

        assertThat(order.getSubtotal()).isEqualByComparingTo("45.00");
        assertThat(order.getDeliveryFee()).isEqualByComparingTo("0.00");
        assertThat(order.getDiscount()).isEqualByComparingTo("2.25");
        assertThat(order.getTotal()).isEqualByComparingTo("42.75");
    }

    @Test
    void shouldRedeemPointsWhenAvailable() {
        standardCustomer.setLoyaltyPoints(20);
        customerRepository.save(standardCustomer);

        OrderCreationCommand command = new OrderCreationCommand(
            standardCustomer.getId(),
            DeliveryType.NORMAL,
            PaymentMethod.CASH,
            List.of(new OrderItemCommand("Pizza", new BigDecimal("15.00"), 2, List.of())),
            10
        );

        CustomerOrder order = orderService.createOrder(command);

        assertThat(order.getDiscount()).isEqualByComparingTo("10.00");
        assertThat(order.getTotal()).isEqualByComparingTo("20.00");
        Customer reloaded = customerRepository.findById(standardCustomer.getId()).orElseThrow();
        assertThat(reloaded.getLoyaltyPoints()).isEqualTo(10);
    }

    @Test
    void shouldNotAllowExpressForStandardCustomer() {
        OrderCreationCommand command = new OrderCreationCommand(
            standardCustomer.getId(),
            DeliveryType.EXPRESS,
            PaymentMethod.CASH,
            List.of(new OrderItemCommand("Sushi", new BigDecimal("30.00"), 1, List.of())),
            0
        );

        assertThatThrownBy(() -> orderService.createOrder(command))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("Express delivery");
    }

    @Test
    void shouldDispatchAndDeliverOrderWhenKitchenReady() {
        OrderCreationCommand command = new OrderCreationCommand(
            standardCustomer.getId(),
            DeliveryType.NORMAL,
            PaymentMethod.CASH,
            List.of(new OrderItemCommand("Tacos", new BigDecimal("12.00"), 3, List.of())),
            0
        );

        CustomerOrder order = orderService.createOrder(command);
        KitchenJob job = order.getKitchenJob();

        kitchenService.startJob(job.getId());
        kitchenService.finishJob(job.getId());

        CustomerOrder dispatched = orderService.dispatch(order.getId());
        assertThat(dispatched.getStatus()).isEqualTo(OrderStatus.SAIU_PARA_ENTREGA);

        CustomerOrder delivered = orderService.deliver(order.getId());
        assertThat(delivered.getStatus()).isEqualTo(OrderStatus.ENTREGUE);
        assertThat(delivered.getPaymentStatus()).isEqualTo(PaymentStatus.CONFIRMED);
        Customer updatedCustomer = customerRepository.findById(standardCustomer.getId()).orElseThrow();
        assertThat(updatedCustomer.getLoyaltyPoints()).isGreaterThan(0);
    }

    private String uniqueEmail() {
        return "user" + UUID.randomUUID() + "@test.com";
    }

    private String uniquePhone() {
        String random = Long.toString(Math.abs(UUID.randomUUID().getMostSignificantBits()));
        if (random.length() < 9) {
            random = (random + "000000000").substring(0, 9);
        }
        return "55" + random.substring(0, 9);
    }
}
