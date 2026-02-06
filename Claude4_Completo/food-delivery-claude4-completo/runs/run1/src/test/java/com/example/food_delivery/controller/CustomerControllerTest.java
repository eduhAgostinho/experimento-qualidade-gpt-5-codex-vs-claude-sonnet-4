package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.domain.enums.CustomerType;
import com.example.food_delivery.exception.BusinessRuleException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    private CreateCustomerRequest createCustomerRequest;
    private CustomerResponse customerResponse;

    @BeforeEach
    void setUp() {
        createCustomerRequest = CreateCustomerRequest.builder()
                .name("João Silva")
                .email("joao@test.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .build();

        customerResponse = CustomerResponse.builder()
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
    void createCustomer_ValidRequest_ShouldReturnCreatedCustomer() throws Exception {
        // Given
        when(customerService.createCustomer(any(CreateCustomerRequest.class))).thenReturn(customerResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createCustomerRequest)))
                .andExpect(status().isCreated())
                .andExpected(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("João Silva"))
                .andExpected(jsonPath("$.email").value("joao@test.com"))
                .andExpected(jsonPath("$.customerType").value("REGULAR"))
                .andExpect(jsonPath("$.loyaltyPoints").value(0));
    }

    @Test
    void createCustomer_InvalidRequest_ShouldReturnBadRequest() throws Exception {
        // Given
        CreateCustomerRequest invalidRequest = CreateCustomerRequest.builder()
                .name("") // Invalid: empty name
                .email("invalid-email") // Invalid: bad email format
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpected(status().isBadRequest())
                .andExpected(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void createCustomer_EmailAlreadyExists_ShouldReturnBadRequest() throws Exception {
        // Given
        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
                .thenThrow(new BusinessRuleException("Customer with email joao@test.com already exists"));

        // When & Then
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createCustomerRequest)))
                .andExpected(status().isBadRequest())
                .andExpected(jsonPath("$.error").value("Business Rule Violation"))
                .andExpected(jsonPath("$.message").value("Customer with email joao@test.com already exists"));
    }

    @Test
    void getCustomerById_ExistingCustomer_ShouldReturnCustomer() throws Exception {
        // Given
        when(customerService.getCustomerById(eq(1L))).thenReturn(customerResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isOk())
                .andExpected(jsonPath("$.id").value(1L))
                .andExpected(jsonPath("$.name").value("João Silva"))
                .andExpected(jsonPath("$.email").value("joao@test.com"));
    }

    @Test
    void getCustomerById_NonExistingCustomer_ShouldReturnNotFound() throws Exception {
        // Given
        when(customerService.getCustomerById(eq(1L)))
                .thenThrow(new ResourceNotFoundException("Customer not found with ID: 1"));

        // When & Then
        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpected(status().isNotFound())
                .andExpected(jsonPath("$.error").value("Resource Not Found"))
                .andExpected(jsonPath("$.message").value("Customer not found with ID: 1"));
    }

    @Test
    void getAllCustomers_ShouldReturnCustomerList() throws Exception {
        // Given
        CustomerResponse customer2 = CustomerResponse.builder()
                .id(2L)
                .name("Maria Silva")
                .email("maria@test.com")
                .phone("11987654322")
                .address("Rua das Palmeiras, 456")
                .customerType(CustomerType.VIP)
                .loyaltyPoints(BigDecimal.valueOf(150))
                .createdAt(LocalDateTime.now())
                .build();

        List<CustomerResponse> customers = Arrays.asList(customerResponse, customer2);
        when(customerService.getAllCustomers()).thenReturn(customers);

        // When & Then
        mockMvc.perform(get("/api/v1/customers"))
                .andExpected(status().isOk())
                .andExpected(jsonPath("$").isArray())
                .andExpected(jsonPath("$.length()").value(2))
                .andExpected(jsonPath("$[0].id").value(1L))
                .andExpected(jsonPath("$[0].name").value("João Silva"))
                .andExpected(jsonPath("$[1].id").value(2L))
                .andExpected(jsonPath("$[1].name").value("Maria Silva"))
                .andExpected(jsonPath("$[1].customerType").value("VIP"));
    }

    @Test
    void getAllCustomers_EmptyList_ShouldReturnEmptyArray() throws Exception {
        // Given
        when(customerService.getAllCustomers()).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/v1/customers"))
                .andExpected(status().isOk())
                .andExpected(jsonPath("$").isArray())
                .andExpected(jsonPath("$.length()").value(0));
    }
}