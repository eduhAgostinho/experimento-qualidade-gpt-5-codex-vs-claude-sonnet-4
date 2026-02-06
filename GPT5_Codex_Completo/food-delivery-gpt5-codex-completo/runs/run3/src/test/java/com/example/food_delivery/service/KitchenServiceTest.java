package com.example.food_delivery.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerTier;
import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.KitchenJobStatus;
import com.example.food_delivery.domain.model.PaymentMethod;
import com.example.food_delivery.domain.model.RestaurantOrder;
import com.example.food_delivery.service.dto.OrderCreationCommand;
import com.example.food_delivery.service.dto.OrderItemCommand;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Transactional
class KitchenServiceTest {

    @Autowired
    private KitchenService kitchenService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerService customerService;

    private RestaurantOrder order;

    @BeforeEach
    void setUp() {
        Customer customer = customerService.create(new Customer("Eve", "eve@example.com", CustomerTier.VIP));
        OrderCreationCommand command = new OrderCreationCommand(
                customer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CASH,
                0,
                List.of(new OrderItemCommand("Toast", BigDecimal.valueOf(8), 1, List.of())));
        order = orderService.create(command);
    }

    @Test
    void shouldStartAndFinishKitchenJob() {
        KitchenJob job = kitchenService.startJob(order.getKitchenJob().getId());
        assertThat(job.getStatus()).isEqualTo(KitchenJobStatus.EM_PREPARO);

        KitchenJob finished = kitchenService.finishJob(job.getId());
        assertThat(finished.getStatus()).isEqualTo(KitchenJobStatus.PRONTO);
    }

    @Test
    void shouldRejectStartingNonQueuedJob() {
        KitchenJob job = kitchenService.startJob(order.getKitchenJob().getId());

        assertThatThrownBy(() -> kitchenService.startJob(job.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("started");
    }

    @Test
    void shouldRejectFinishingBeforeStart() {
        assertThatThrownBy(() -> kitchenService.finishJob(order.getKitchenJob().getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("finished");
    }
}
