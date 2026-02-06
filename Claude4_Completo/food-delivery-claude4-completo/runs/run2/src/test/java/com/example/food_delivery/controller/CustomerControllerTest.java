package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for CustomerController
 */
@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    private CustomerResponse customerResponse;
    private CreateCustomerRequest createRequest;

    @BeforeEach
    void setUp() {
        customerResponse = CustomerResponse.builder()
                .id(1L)
                .name("João Silva")
                .email("joao.silva@email.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .loyaltyTier(com.example.food_delivery.domain.enums.LoyaltyTier.NORMAL)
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
    void createCustomer_Success() throws Exception {
        // Given
        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
                .thenReturn(customerResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao.silva@email.com"))
                .andExpect(jsonPath("$.phone").value("11987654321"))
                .andExpect(jsonPath("$.address").value("Rua das Flores, 123"));
    }

    @Test
    void createCustomer_ValidationError() throws Exception {
        // Given
        CreateCustomerRequest invalidRequest = CreateCustomerRequest.builder()
                .name("") // Invalid - empty name
                .email("invalid-email") // Invalid email format
                .phone("123") // Invalid - too short
                .address("")
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCustomer_BusinessException() throws Exception {
        // Given
        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
                .thenThrow(new BusinessException("Customer with email already exists"));

        // When & Then
        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Customer with email already exists"));
    }

    @Test
    void getCustomer_Success() throws Exception {
        // Given
        when(customerService.findCustomerById(1L)).thenReturn(customerResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao.silva@email.com"));
    }

    @Test
    void getCustomer_NotFound() throws Exception {
        // Given
        when(customerService.findCustomerById(1L))
                .thenThrow(new ResourceNotFoundException("Customer not found with ID: 1"));

        // When & Then
        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Customer not found with ID: 1"));
    }

    @Test
    void getAllCustomers_Success() throws Exception {
        // Given
        Page<CustomerResponse> customerPage = new PageImpl<>(Arrays.asList(customerResponse), 
                PageRequest.of(0, 20), 1);
        when(customerService.findAllCustomers(any())).thenReturn(customerPage);

        // When & Then
        mockMvc.perform(get("/api/v1/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].name").value("João Silva"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(20));
    }
}