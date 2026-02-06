package com.example.food_delivery.api.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.food_delivery.api.dto.customer.CustomerRequest;
import com.example.food_delivery.domain.customer.Customer;
import com.example.food_delivery.domain.customer.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void clean() {
        customerRepository.deleteAll();
    }

    @Test
    void shouldCreateCustomerSuccessfully() throws Exception {
        CustomerRequest request = new CustomerRequest("Julia", "julia@test.com", "5511999999999", null);

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Julia"));
    }

    @Test
    void shouldReturnErrorWhenEmailDuplicate() throws Exception {
        customerRepository.save(new Customer("Joao", "joao@test.com", "5511888888888"));
        CustomerRequest request = new CustomerRequest("Joao", "joao@test.com", "5511111111111", null);

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.message", containsString("Email already registered")));
    }

    @Test
    void shouldFetchCustomerById() throws Exception {
        Customer customer = customerRepository.save(new Customer("Luis", "luis@test.com", "5511222333444"));

        mockMvc.perform(get("/api/v1/customers/" + customer.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("luis@test.com"));
    }
}
