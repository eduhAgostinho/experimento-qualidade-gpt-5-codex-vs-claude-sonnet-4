package com.example.food_delivery.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerTier;
import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.PaymentMethod;
import com.example.food_delivery.domain.model.RestaurantOrder;
import com.example.food_delivery.service.dto.OrderCreationCommand;
import com.example.food_delivery.service.dto.OrderItemCommand;
import com.example.food_delivery.service.dto.OrderItemModifierCommand;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Transactional
class OrderServiceRulesTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerService customerService;

        @Autowired
        private KitchenService kitchenService;

    private Customer regularCustomer;
    private Customer vipCustomer;
    private Customer vipPlusCustomer;

    @BeforeEach
    void setUp() {
        regularCustomer = customerService.create(new Customer("Bob", "bob@example.com", CustomerTier.REGULAR));
        vipCustomer = customerService.create(new Customer("Carol", "carol@example.com", CustomerTier.VIP));
        vipPlusCustomer = customerService.create(new Customer("Dave", "dave@example.com", CustomerTier.VIP_PLUS));
    }

    @Test
    void shouldRejectExpressForRegularCustomer() {
        OrderCreationCommand command = new OrderCreationCommand(
                regularCustomer.getId(),
                DeliveryType.EXPRESS,
                PaymentMethod.CASH,
                0,
                List.of(new OrderItemCommand("Salad", BigDecimal.valueOf(12), 1, List.of())));

        assertThatThrownBy(() -> orderService.create(command))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Express");
    }

    @Test
    void shouldRejectWhenPointsExceedBalance() {
        OrderCreationCommand command = new OrderCreationCommand(
                vipCustomer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CASH,
                10,
                List.of(new OrderItemCommand("Soup", BigDecimal.valueOf(18), 1, List.of())));

        assertThatThrownBy(() -> orderService.create(command))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("loyalty points");
    }

    @Test
    void shouldApplyVipPlusDiscountsAndRedeemPoints() {
        vipPlusCustomer.addPoints(20);
        customerService.persist(vipPlusCustomer);

        OrderCreationCommand command = new OrderCreationCommand(
                vipPlusCustomer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CASH,
                5,
                List.of(new OrderItemCommand("Pasta", BigDecimal.valueOf(15), 1, List.of(
                        new OrderItemModifierCommand("Extra sauce", BigDecimal.valueOf(0))
                ))));

        RestaurantOrder order = orderService.create(command);

        assertThat(order.getPointsDiscountValue()).isEqualByComparingTo(BigDecimal.valueOf(5));
        assertThat(order.getLoyaltyDiscountValue()).isEqualByComparingTo(BigDecimal.valueOf(1.5));
        assertThat(order.getDeliveryFee()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(order.getTotalValue()).isEqualByComparingTo(BigDecimal.valueOf(8.5));
        assertThat(order.getLoyaltyPointsUsed()).isEqualTo(5);
        assertThat(order.getCustomer().getLoyaltyPoints()).isEqualTo(15);
    }

        @Test
        void shouldRejectDeliveryWhenPaymentIsNotCash() {
                OrderCreationCommand command = new OrderCreationCommand(
                                vipCustomer.getId(),
                                DeliveryType.NORMAL,
                                PaymentMethod.CARD,
                                0,
                                List.of(new OrderItemCommand("Steak", BigDecimal.valueOf(40), 1, List.of())));

                RestaurantOrder order = orderService.create(command);

                kitchenService.startJob(order.getKitchenJob().getId());
                kitchenService.finishJob(order.getKitchenJob().getId());
                orderService.dispatch(order.getId());

                assertThatThrownBy(() -> orderService.deliver(order.getId()))
                                .isInstanceOf(BusinessException.class)
                                .hasMessageContaining("CASH");
        }
}
