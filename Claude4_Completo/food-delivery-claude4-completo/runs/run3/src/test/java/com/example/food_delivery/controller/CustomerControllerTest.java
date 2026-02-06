package com.example.food_delivery.controller;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@DisplayName("CustomerController Integration Tests")
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    private CreateCustomerRequest createRequest;
    private CustomerResponse customerResponse;

    @BeforeEach
    void setUp() {
        createRequest = CreateCustomerRequest.builder()
                .name("João Silva")
                .email("joao@email.com")
                .phoneNumber("11999999999")
                .address("Rua A, 123")
                .build();

        customerResponse = CustomerResponse.builder()
                .id(1L)
                .name("João Silva")
                .email("joao@email.com")
                .phoneNumber("11999999999")
                .address("Rua A, 123")
                .loyaltyTier(LoyaltyTier.NORMAL)
                .loyaltyPoints(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/customers - Deve criar cliente com sucesso")
    void shouldCreateCustomerSuccessfully() throws Exception {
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
                .andExpect(jsonPath("$.email").value("joao@email.com"))
                .andExpect(jsonPath("$.loyaltyTier").value("NORMAL"));
    }

    @Test
    @DisplayName("POST /api/v1/customers - Deve retornar erro de validação")
    void shouldReturnValidationError() throws Exception {
        // Given
        CreateCustomerRequest invalidRequest = CreateCustomerRequest.builder()
                .name("") // Nome vazio
                .email("email-invalido") // Email inválido
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    @DisplayName("POST /api/v1/customers - Deve retornar erro de negócio")
    void shouldReturnBusinessError() throws Exception {
        // Given
        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
                .thenThrow(new BusinessException("Já existe um cliente cadastrado com este email"));

        // When & Then
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Business Rule Violation"))
                .andExpect(jsonPath("$.message").value("Já existe um cliente cadastrado com este email"));
    }

    @Test
    @DisplayName("GET /api/v1/customers/{id} - Deve buscar cliente por ID")
    void shouldFindCustomerById() throws Exception {
        // Given
        when(customerService.findById(1L)).thenReturn(customerResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("João Silva"));
    }

    @Test
    @DisplayName("GET /api/v1/customers/{id} - Deve retornar 404 quando cliente não encontrado")
    void shouldReturn404WhenCustomerNotFound() throws Exception {
        // Given
        when(customerService.findById(999L))
                .thenThrow(new ResourceNotFoundException("Cliente", "id", 999L));

        // When & Then
        mockMvc.perform(get("/api/v1/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Resource Not Found"));
    }

    @Test
    @DisplayName("GET /api/v1/customers - Deve listar clientes com paginação")
    void shouldListCustomersWithPagination() throws Exception {
        // Given
        Page<CustomerResponse> customerPage = new PageImpl<>(
                List.of(customerResponse), 
                PageRequest.of(0, 10), 
                1
        );
        when(customerService.findAll(any())).thenReturn(customerPage);

        // When & Then
        mockMvc.perform(get("/api/v1/customers")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/customers/email/{email} - Deve buscar cliente por email")
    void shouldFindCustomerByEmail() throws Exception {
        // Given
        when(customerService.findByEmail("joao@email.com")).thenReturn(customerResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/customers/email/joao@email.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("joao@email.com"));
    }
}