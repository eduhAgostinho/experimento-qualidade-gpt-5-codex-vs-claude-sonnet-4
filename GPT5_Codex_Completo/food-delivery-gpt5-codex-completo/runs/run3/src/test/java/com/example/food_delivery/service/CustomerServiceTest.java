package com.example.food_delivery.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerTier;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Transactional
class CustomerServiceTest {

    @Autowired
    private CustomerService customerService;

    @Test
    void shouldCreateCustomerAndPreventDuplicateEmails() {
        Customer first = customerService.create(new Customer("Frank", "frank@example.com", CustomerTier.REGULAR));
        assertThat(first.getId()).isNotNull();

        assertThatThrownBy(() -> customerService.create(new Customer("Frank Clone", "frank@example.com", CustomerTier.VIP)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("e-mail");
    }
}
