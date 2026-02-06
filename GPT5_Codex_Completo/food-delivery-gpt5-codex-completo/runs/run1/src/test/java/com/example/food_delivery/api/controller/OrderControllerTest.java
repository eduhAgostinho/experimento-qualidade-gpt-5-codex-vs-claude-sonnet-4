package com.example.food_delivery.api.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.food_delivery.api.dto.order.CreateOrderRequest;
import com.example.food_delivery.api.dto.order.OrderItemRequest;
import com.example.food_delivery.domain.customer.Customer;
import com.example.food_delivery.domain.customer.CustomerRepository;
import com.example.food_delivery.domain.order.DeliveryType;
import com.example.food_delivery.domain.order.PaymentMethod;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    private Customer customer;

    @BeforeEach
    void setup() {
        customer = customerRepository.save(new Customer("Carla", uniqueEmail(), uniquePhone()));
    }

    @Test
    void shouldCreateOrderSuccessfully() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest(
            customer.getId(),
            DeliveryType.NORMAL,
            PaymentMethod.CASH,
            List.of(new OrderItemRequest("Burger", new BigDecimal("18.00"), 1, List.of())),
            0
        );

        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.total").value(28.0))
            .andExpect(jsonPath("$.deliveryFee").value(10.0));
    }

    @Test
    void shouldReturnBadRequestWhenItemsMissing() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest(
            customer.getId(),
            DeliveryType.NORMAL,
            PaymentMethod.CASH,
            List.of(),
            0
        );

        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("Validation failed")));
    }

    private String uniqueEmail() {
        return "client" + System.nanoTime() + "@test.com";
    }

    private String uniquePhone() {
        return "55" + System.nanoTime();
    }
}
