package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.Customer;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerService Tests")
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CreateCustomerRequest createRequest;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("João Silva")
                .email("joao@email.com")
                .phoneNumber("11999999999")
                .address("Rua A, 123")
                .loyaltyTier(LoyaltyTier.NORMAL)
                .loyaltyPoints(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .build();

        createRequest = CreateCustomerRequest.builder()
                .name("João Silva")
                .email("joao@email.com")
                .phoneNumber("11999999999")
                .address("Rua A, 123")
                .build();
    }

    @Test
    @DisplayName("Deve criar cliente com sucesso")
    void shouldCreateCustomerSuccessfully() {
        // Given
        when(customerRepository.existsByEmail(createRequest.getEmail())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // When
        CustomerResponse response = customerService.createCustomer(createRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(customer.getId());
        assertThat(response.getName()).isEqualTo(customer.getName());
        assertThat(response.getEmail()).isEqualTo(customer.getEmail());
        assertThat(response.getLoyaltyTier()).isEqualTo(LoyaltyTier.NORMAL);
        assertThat(response.getLoyaltyPoints()).isEqualTo(BigDecimal.ZERO);

        verify(customerRepository).existsByEmail(createRequest.getEmail());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    @DisplayName("Deve lançar exceção quando email já existe")
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // Given
        when(customerRepository.existsByEmail(createRequest.getEmail())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> customerService.createCustomer(createRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Já existe um cliente cadastrado com este email");

        verify(customerRepository).existsByEmail(createRequest.getEmail());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Deve buscar cliente por ID com sucesso")
    void shouldFindCustomerByIdSuccessfully() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When
        CustomerResponse response = customerService.findById(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(customer.getId());
        assertThat(response.getName()).isEqualTo(customer.getName());

        verify(customerRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção quando cliente não encontrado por ID")
    void shouldThrowExceptionWhenCustomerNotFoundById() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Cliente não encontrado(a) com id: 1");

        verify(customerRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve listar clientes com paginação")
    void shouldFindAllCustomersWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Customer> customerPage = new PageImpl<>(List.of(customer), pageable, 1);
        when(customerRepository.findAll(pageable)).thenReturn(customerPage);

        // When
        Page<CustomerResponse> response = customerService.findAll(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getId()).isEqualTo(customer.getId());
        assertThat(response.getTotalElements()).isEqualTo(1);

        verify(customerRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Deve buscar cliente por email com sucesso")
    void shouldFindCustomerByEmailSuccessfully() {
        // Given
        String email = "joao@email.com";
        when(customerRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(customer));

        // When
        CustomerResponse response = customerService.findByEmail(email);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo(email);

        verify(customerRepository).findByEmailIgnoreCase(email);
    }

    @Test
    @DisplayName("Deve lançar exceção quando cliente não encontrado por email")
    void shouldThrowExceptionWhenCustomerNotFoundByEmail() {
        // Given
        String email = "naoexiste@email.com";
        when(customerRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.findByEmail(email))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Cliente não encontrado(a) com email: naoexiste@email.com");

        verify(customerRepository).findByEmailIgnoreCase(email);
    }

    @Test
    @DisplayName("Deve buscar entidade cliente por ID")
    void shouldFindEntityById() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When
        Customer result = customerService.findEntityById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(customer.getId());

        verify(customerRepository).findById(1L);
    }
}