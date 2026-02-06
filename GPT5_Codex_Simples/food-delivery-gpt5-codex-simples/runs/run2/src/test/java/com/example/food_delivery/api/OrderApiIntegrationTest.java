package com.example.food_delivery.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.LoyaltyTier;
import com.example.food_delivery.domain.repository.CustomerRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class OrderApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void setup() {
        customerRepository.deleteAll();
    }

    @Test
    @DisplayName("Deve criar pedido com benefícios VIP e concluir fluxo")
    void shouldCreateOrderWithVipBenefitsAndCompleteFlow() throws Exception {
        Customer vipCustomer = new Customer();
        vipCustomer.setName("Cliente VIP");
        vipCustomer.setEmail("vip@example.com");
        vipCustomer.setLoyaltyTier(LoyaltyTier.VIP);
        vipCustomer.setLoyaltyPoints(40);
        Customer savedCustomer = customerRepository.save(vipCustomer);

        OrderItemRequestPayload item = new OrderItemRequestPayload("Pizza", BigDecimal.valueOf(20.00), 2,
                List.of());
        OrderCreatePayload payload = new OrderCreatePayload(savedCustomer.getId(), DeliveryType.NORMAL,
                List.of(item), 5);

        MvcResult createResult = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deliveryFee").value(0.0))
                .andExpect(jsonPath("$.discountTotal").value(2.0))
                .andExpect(jsonPath("$.pointsUsed").value(5))
                .andExpect(jsonPath("$.status").value("CRIADO"))
                .andReturn();

        JsonNode orderNode = objectMapper.readTree(createResult.getResponse().getContentAsString(StandardCharsets.UTF_8));
        long orderId = orderNode.get("id").asLong();
        long jobId = orderNode.get("kitchenJob").get("id").asLong();

        mockMvc.perform(put("/api/v1/kitchen/jobs/{id}/start", jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_PREPARO"));

        mockMvc.perform(put("/api/v1/kitchen/jobs/{id}/finish", jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PRONTO"));

        mockMvc.perform(put("/api/v1/orders/{id}/dispatch", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SAIU_PARA_ENTREGA"));

        mockMvc.perform(put("/api/v1/orders/{id}/deliver", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"))
                .andExpect(jsonPath("$.paymentStatus").value("CONFIRMED"))
                .andExpect(jsonPath("$.pointsEarned").value(3));

        Customer reloaded = customerRepository.findById(savedCustomer.getId()).orElseThrow();
        assertThat(reloaded.getLoyaltyPoints()).isEqualTo(38);
    }

    @Test
    @DisplayName("Deve rejeitar entrega express para cliente regular")
    void shouldRejectExpressDeliveryForRegularCustomer() throws Exception {
        Customer regularCustomer = new Customer();
        regularCustomer.setName("Cliente Regular");
        regularCustomer.setEmail("regular@example.com");
        regularCustomer.setLoyaltyTier(LoyaltyTier.REGULAR);
        Customer savedCustomer = customerRepository.save(regularCustomer);

        OrderItemRequestPayload item = new OrderItemRequestPayload("Burger", BigDecimal.valueOf(15.00), 1, List.of());
        OrderCreatePayload payload = new OrderCreatePayload(savedCustomer.getId(), DeliveryType.EXPRESS,
                List.of(item), 0);

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isUnprocessableEntity());
    }

    private record OrderCreatePayload(Long customerId, DeliveryType deliveryType,
                                      List<OrderItemRequestPayload> items, Integer pointsToUse) {
    }

    private record OrderItemRequestPayload(String name, BigDecimal unitPrice, int quantity,
                                           List<ModifierPayload> modifiers) {
    }

    private record ModifierPayload(String description, BigDecimal priceImpact) {
    }
}
