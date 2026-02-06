package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.Customer;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CustomerService
 */
@ExtendWith(MockitoExtension.class)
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
                .email("joao.silva@email.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .loyaltyTier(LoyaltyTier.NORMAL)
                .loyaltyPoints(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createRequest = CreateCustomerRequest.builder()
                .name("João Silva")
                .email("joao.silva@email.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .build();
    }

    @Test
    void createCustomer_Success() {
        // Given
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // When
        CustomerResponse result = customerService.createCustomer(createRequest);

        // Then
        assertNotNull(result);
        assertEquals(customer.getId(), result.getId());
        assertEquals(customer.getName(), result.getName());
        assertEquals(customer.getEmail(), result.getEmail());
        assertEquals(customer.getPhone(), result.getPhone());
        assertEquals(customer.getAddress(), result.getAddress());
        assertEquals(customer.getLoyaltyTier(), result.getLoyaltyTier());
        assertEquals(customer.getLoyaltyPoints(), result.getLoyaltyPoints());

        verify(customerRepository).existsByEmail(createRequest.getEmail());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createCustomer_EmailAlreadyExists_ThrowsBusinessException() {
        // Given
        when(customerRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> customerService.createCustomer(createRequest));
        
        assertTrue(exception.getMessage().contains("already exists"));
        verify(customerRepository).existsByEmail(createRequest.getEmail());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void findCustomerById_Success() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When
        CustomerResponse result = customerService.findCustomerById(1L);

        // Then
        assertNotNull(result);
        assertEquals(customer.getId(), result.getId());
        assertEquals(customer.getName(), result.getName());
        assertEquals(customer.getEmail(), result.getEmail());

        verify(customerRepository).findById(1L);
    }

    @Test
    void findCustomerById_NotFound_ThrowsResourceNotFoundException() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, 
            () -> customerService.findCustomerById(1L));
        
        assertTrue(exception.getMessage().contains("Customer not found"));
        verify(customerRepository).findById(1L);
    }

    @Test
    void findAllCustomers_Success() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Customer> customerPage = new PageImpl<>(Arrays.asList(customer));
        when(customerRepository.findAll(pageable)).thenReturn(customerPage);

        // When
        Page<CustomerResponse> result = customerService.findAllCustomers(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(customer.getId(), result.getContent().get(0).getId());

        verify(customerRepository).findAll(pageable);
    }

    @Test
    void addLoyaltyPoints_Success() {
        // Given
        BigDecimal pointsToAdd = new BigDecimal("100");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // When
        CustomerResponse result = customerService.addLoyaltyPoints(1L, pointsToAdd);

        // Then
        assertNotNull(result);
        verify(customerRepository).findById(1L);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void useLoyaltyPoints_Success() {
        // Given
        customer.setLoyaltyPoints(new BigDecimal("100"));
        BigDecimal pointsToUse = new BigDecimal("50");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // When
        boolean result = customerService.useLoyaltyPoints(1L, pointsToUse);

        // Then
        assertTrue(result);
        verify(customerRepository).findById(1L);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void useLoyaltyPoints_InsufficientPoints_ThrowsBusinessException() {
        // Given
        customer.setLoyaltyPoints(new BigDecimal("30"));
        BigDecimal pointsToUse = new BigDecimal("50");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> customerService.useLoyaltyPoints(1L, pointsToUse));
        
        assertTrue(exception.getMessage().contains("Insufficient loyalty points"));
        verify(customerRepository).findById(1L);
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void findCustomerEntityById_Success() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When
        Customer result = customerService.findCustomerEntityById(1L);

        // Then
        assertNotNull(result);
        assertEquals(customer.getId(), result.getId());
        assertEquals(customer.getName(), result.getName());

        verify(customerRepository).findById(1L);
    }

    @Test
    void findCustomerEntityById_NotFound_ThrowsResourceNotFoundException() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, 
            () -> customerService.findCustomerEntityById(1L));
        
        assertTrue(exception.getMessage().contains("Customer not found"));
        verify(customerRepository).findById(1L);
    }
}