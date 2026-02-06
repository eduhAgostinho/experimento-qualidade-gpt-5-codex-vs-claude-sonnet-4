package com.example.food_delivery.service;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class CustomerServiceImplTest {

    @Autowired
    private CustomerService customerService;

    @Test
    void shouldCreateCustomer() {
        Customer customer = Customer.builder()
                .name("Ana")
                .email("ana@example.com")
                .loyaltyTier(LoyaltyTier.REGULAR)
                .build();

        Customer created = customerService.createCustomer(customer);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getLoyaltyPoints()).isZero();
        assertThat(created.getLoyaltyTier()).isEqualTo(LoyaltyTier.REGULAR);
    }

    @Test
    void shouldNotAllowDuplicatedEmail() {
        Customer customer = Customer.builder()
                .name("Bruno")
                .email("bruno@example.com")
                .build();
        customerService.createCustomer(customer);

        Customer duplicated = Customer.builder()
                .name("Bruno 2")
                .email("bruno@example.com")
                .build();

        assertThrows(BusinessException.class, () -> customerService.createCustomer(duplicated));
    }

    @Test
    void shouldThrowWhenCustomerNotFound() {
        assertThrows(NotFoundException.class, () -> customerService.findById(999L));
    }
}
