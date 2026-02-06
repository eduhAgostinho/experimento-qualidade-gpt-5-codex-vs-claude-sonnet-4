package com.example.food_delivery.service;

import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.repository.CustomerRepository;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.service.command.OrderCreationCommand;
import com.example.food_delivery.service.command.OrderItemCommand;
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
class KitchenJobServiceImplTest {

    @Autowired
    private KitchenJobService kitchenJobService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private CustomerRepository customerRepository;

    @MockBean
    private Clock clock;

    @BeforeEach
    void configureClock() {
        Instant base = Instant.parse("2024-02-01T12:00:00Z");
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
        when(clock.instant()).thenReturn(base, base.plusSeconds(60), base.plusSeconds(120));
    }

    @Test
    void shouldTransitionFromQueueToInProgressAndReady() {
        Customer customer = createCustomer();
        CustomerOrder order = orderService.createOrder(new OrderCreationCommand(
                customer.getId(),
                com.example.food_delivery.domain.enums.DeliveryType.NORMAL,
                com.example.food_delivery.domain.enums.PaymentMethod.CARD,
                0,
                List.of(new OrderItemCommand("Risoto", BigDecimal.valueOf(35.00), 1, List.of()))
        ));

        KitchenJob started = kitchenJobService.startJob(order.getKitchenJob().getId());
        assertThat(started.getStatus()).isEqualTo(KitchenJobStatus.EM_PREPARO);
        assertThat(started.getStartedAt()).isNotNull();

        KitchenJob finished = kitchenJobService.finishJob(order.getKitchenJob().getId());
        assertThat(finished.getStatus()).isEqualTo(KitchenJobStatus.PRONTO);
        assertThat(finished.getFinishedAt()).isNotNull();
    }

    @Test
    void shouldNotFinishJobThatWasNotStarted() {
        Customer customer = createCustomer();
        CustomerOrder order = orderService.createOrder(new OrderCreationCommand(
                customer.getId(),
                com.example.food_delivery.domain.enums.DeliveryType.NORMAL,
                com.example.food_delivery.domain.enums.PaymentMethod.CARD,
                0,
                List.of(new OrderItemCommand("Massa", BigDecimal.valueOf(22.00), 1, List.of()))
        ));

        assertThrows(BusinessException.class, () -> kitchenJobService.finishJob(order.getKitchenJob().getId()));
    }

    private Customer createCustomer() {
        Customer customer = Customer.builder()
                .name("João")
                .email("joao.kitchen@example.com")
                .loyaltyTier(LoyaltyTier.REGULAR)
                .build();
        Customer saved = customerService.createCustomer(customer);
        customerRepository.flush();
        return saved;
    }
}
