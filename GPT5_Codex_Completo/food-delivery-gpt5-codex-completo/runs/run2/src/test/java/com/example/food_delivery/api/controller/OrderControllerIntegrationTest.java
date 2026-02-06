package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.OrderCreateRequest;
import com.example.food_delivery.api.dto.OrderItemModifierRequest;
import com.example.food_delivery.api.dto.OrderItemRequest;
import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import com.example.food_delivery.domain.enums.PaymentMethod;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.CustomerOrder;
import com.example.food_delivery.service.CustomerService;
import com.example.food_delivery.service.KitchenJobService;
import com.example.food_delivery.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private KitchenJobService kitchenJobService;

    @Autowired
    private OrderService orderService;

    @MockBean
    private Clock clock;

    @BeforeEach
    void setupClock() {
        Instant base = Instant.parse("2024-03-01T09:00:00Z");
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
        when(clock.instant()).thenReturn(base, base.plusSeconds(60), base.plusSeconds(120), base.plusSeconds(180));
    }

    @Test
    void shouldCreateDispatchAndDeliverOrder() throws Exception {
        Customer customer = customerService.createCustomer(Customer.builder()
                .name("Olivia")
                .email("olivia@example.com")
                .loyaltyTier(LoyaltyTier.VIP_PLUS)
                .build());

        OrderCreateRequest request = new OrderCreateRequest(
                customer.getId(),
                DeliveryType.NORMAL,
                PaymentMethod.CASH,
                0,
                List.of(new OrderItemRequest(
                        "Bowl",
                        BigDecimal.valueOf(25.00),
                        2,
                        List.of(new OrderItemModifierRequest("Molho especial", BigDecimal.valueOf(3.00)))
                ))
        );

        String orderJson = objectMapper.writeValueAsString(request);

        String response = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("CRIADO")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        CustomerOrder order = orderService.findOrder(objectMapper.readTree(response).get("id").asLong());

        kitchenJobService.startJob(order.getKitchenJob().getId());
        kitchenJobService.finishJob(order.getKitchenJob().getId());

        mockMvc.perform(put("/api/v1/orders/" + order.getId() + "/dispatch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("SAIU_PARA_ENTREGA")));

        mockMvc.perform(put("/api/v1/orders/" + order.getId() + "/deliver"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ENTREGUE")))
                .andExpect(jsonPath("$.payment.status", is("PAID")));

        mockMvc.perform(get("/api/v1/orders/" + order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(order.getId().intValue())));
    }
}
