package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.Customer;
import com.example.food_delivery.domain.enums.CustomerType;
import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.exception.BusinessRuleException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private CreateCustomerRequest createCustomerRequest;
    private Customer customer;

    @BeforeEach
    void setUp() {
        createCustomerRequest = CreateCustomerRequest.builder()
                .name("João Silva")
                .email("joao@test.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .build();

        customer = Customer.builder()
                .id(1L)
                .name("João Silva")
                .email("joao@test.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .customerType(CustomerType.REGULAR)
                .loyaltyPoints(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createCustomer_Success() {
        // Given
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // When
        CustomerResponse response = customerService.createCustomer(createCustomerRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("João Silva");
        assertThat(response.getEmail()).isEqualTo("joao@test.com");
        assertThat(response.getCustomerType()).isEqualTo(CustomerType.REGULAR);
        assertThat(response.getLoyaltyPoints()).isEqualTo(BigDecimal.ZERO);

        verify(customerRepository).existsByEmail("joao@test.com");
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createCustomer_EmailAlreadyExists_ThrowsBusinessRuleException() {
        // Given
        when(customerRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> customerService.createCustomer(createCustomerRequest))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Customer with email joao@test.com already exists");

        verify(customerRepository).existsByEmail("joao@test.com");
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getCustomerById_Success() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When
        CustomerResponse response = customerService.getCustomerById(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("João Silva");
        assertThat(response.getEmail()).isEqualTo("joao@test.com");

        verify(customerRepository).findById(1L);
    }

    @Test
    void getCustomerById_NotFound_ThrowsResourceNotFoundException() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.getCustomerById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found with ID: 1");

        verify(customerRepository).findById(1L);
    }

    @Test
    void getAllCustomers_Success() {
        // Given
        Customer customer2 = Customer.builder()
                .id(2L)
                .name("Maria Silva")
                .email("maria@test.com")
                .phone("11987654322")
                .address("Rua das Palmeiras, 456")
                .customerType(CustomerType.VIP)
                .loyaltyPoints(BigDecimal.valueOf(150))
                .createdAt(LocalDateTime.now())
                .build();

        when(customerRepository.findAll()).thenReturn(Arrays.asList(customer, customer2));

        // When
        List<CustomerResponse> responses = customerService.getAllCustomers();

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getId()).isEqualTo(1L);
        assertThat(responses.get(0).getName()).isEqualTo("João Silva");
        assertThat(responses.get(1).getId()).isEqualTo(2L);
        assertThat(responses.get(1).getName()).isEqualTo("Maria Silva");
        assertThat(responses.get(1).getCustomerType()).isEqualTo(CustomerType.VIP);

        verify(customerRepository).findAll();
    }

    @Test
    void getAllCustomers_EmptyList() {
        // Given
        when(customerRepository.findAll()).thenReturn(Arrays.asList());

        // When
        List<CustomerResponse> responses = customerService.getAllCustomers();

        // Then
        assertThat(responses).isEmpty();

        verify(customerRepository).findAll();
    }

    @Test
    void getCustomerEntityById_Success() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When
        Customer result = customerService.getCustomerEntityById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("João Silva");

        verify(customerRepository).findById(1L);
    }

    @Test
    void getCustomerEntityById_NotFound_ThrowsResourceNotFoundException() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.getCustomerEntityById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found with ID: 1");

        verify(customerRepository).findById(1L);
    }
}