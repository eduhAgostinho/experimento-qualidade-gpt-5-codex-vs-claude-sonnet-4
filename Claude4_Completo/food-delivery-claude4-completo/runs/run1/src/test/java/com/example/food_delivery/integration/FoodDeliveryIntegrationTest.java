package com.example.food_delivery.integration;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.request.CreateOrderRequest;
import com.example.food_delivery.dto.request.CreateOrderItemRequest;
import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.PaymentMethod;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class FoodDeliveryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void completeOrderFlow_ShouldWorkEndToEnd() throws Exception {
        // 1. Create customer
        CreateCustomerRequest customerRequest = CreateCustomerRequest.builder()
                .name("João Silva")
                .email("joao@test.com")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .build();

        String customerResponse = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequest)))
                .andExpected(status().isCreated())
                .andExpected(jsonPath("$.id").exists())
                .andExpected(jsonPath("$.name").value("João Silva"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract customer ID for next steps
        Long customerId = objectMapper.readTree(customerResponse).get("id").asLong();

        // 2. Create order
        CreateOrderItemRequest orderItemRequest = CreateOrderItemRequest.builder()
                .menuItemId(1L) // Assuming menu item with ID 1 exists from data.sql
                .quantity(2)
                .build();

        CreateOrderRequest orderRequest = CreateOrderRequest.builder()
                .customerId(customerId)
                .paymentMethod(PaymentMethod.CASH)
                .deliveryType(DeliveryType.NORMAL)
                .items(Arrays.asList(orderItemRequest))
                .build();

        String orderResponse = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpected(status().isCreated())
                .andExpected(jsonPath("$.id").exists())
                .andExpected(jsonPath("$.status").value("CRIADO"))
                .andExpected(jsonPath("$.customer.id").value(customerId))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long orderId = objectMapper.readTree(orderResponse).get("id").asLong();
        Long kitchenJobId = objectMapper.readTree(orderResponse).get("kitchenJob").get("id").asLong();

        // 3. Start kitchen job
        mockMvc.perform(put("/api/v1/kitchen/jobs/" + kitchenJobId + "/start"))
                .andExpected(status().isOk())
                .andExpected(jsonPath("$.status").value("EM_PREPARO"));

        // 4. Finish kitchen job
        mockMvc.perform(put("/api/v1/kitchen/jobs/" + kitchenJobId + "/finish"))
                .andExpected(status().isOk())
                .andExpected(jsonPath("$.status").value("PRONTO"));

        // 5. Dispatch order
        mockMvc.perform(put("/api/v1/orders/" + orderId + "/dispatch"))
                .andExpect(status().isOk())
                .andExpected(jsonPath("$.status").value("SAIU_PARA_ENTREGA"))
                .andExpected(jsonPath("$.dispatchedAt").exists());

        // 6. Deliver order
        mockMvc.perform(put("/api/v1/orders/" + orderId + "/deliver"))
                .andExpected(status().isOk())
                .andExpected(jsonPath("$.status").value("ENTREGUE"))
                .andExpected(jsonPath("$.deliveredAt").exists())
                .andExpected(jsonPath("$.paymentConfirmed").value(true));

        // 7. Verify customer got loyalty points
        mockMvc.perform(get("/api/v1/customers/" + customerId))
                .andExpected(status().isOk())
                .andExpected(jsonPath("$.loyaltyPoints").isNumber())
                .andExpected(jsonPath("$.loyaltyPoints").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    @Test
    void getAllKitchenJobs_ShouldReturnJobs() throws Exception {
        mockMvc.perform(get("/api/v1/kitchen/jobs"))
                .andExpected(status().isOk())
                .andExpected(jsonPath("$").isArray());
    }

    @Test
    void getCustomerById_NonExisting_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/customers/999"))
                .andExpected(status().isNotFound())
                .andExpected(jsonPath("$.error").value("Resource Not Found"));
    }

    @Test
    void createCustomer_InvalidEmail_ShouldReturn400() throws Exception {
        CreateCustomerRequest invalidRequest = CreateCustomerRequest.builder()
                .name("João Silva")
                .email("invalid-email")
                .phone("11987654321")
                .address("Rua das Flores, 123")
                .build();

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpected(status().isBadRequest())
                .andExpected(jsonPath("$.error").value("Validation Failed"));
    }
}