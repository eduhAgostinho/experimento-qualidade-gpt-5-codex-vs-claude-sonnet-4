package com.example.fooddelivery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAndCompleteOrderLifecycle() throws Exception {
        Long customerId = createCustomer("Alice", "alice@example.com", "VIP");

        String orderPayload = """
                {
                  "customerId": %d,
                  "deliveryType": "NORMAL",
                  "items": [
                    {
                      "name": "Pizza Margherita",
                      "unitPrice": 50.00,
                      "quantity": 1,
                      "modifiers": [
                        { "description": "Extra queijo", "price": 2.00 },
                        { "description": "Sem cebola", "price": 0.00 }
                      ]
                    }
                  ],
                  "loyaltyPointsToRedeem": 0
                }
                """.formatted(customerId);

        MvcResult orderResult = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderPayload))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode orderJson = toJson(orderResult);
        Long orderId = orderJson.get("id").asLong();
        Long kitchenJobId = orderJson.get("kitchenJob").get("id").asLong();

        mockMvc.perform(put("/api/v1/kitchen/jobs/{id}/start", kitchenJobId))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/kitchen/jobs/{id}/finish", kitchenJobId))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/orders/{id}/dispatch", orderId))
                .andExpect(status().isOk());

        MvcResult deliverResult = mockMvc.perform(put("/api/v1/orders/{id}/deliver", orderId))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode deliveredOrder = toJson(deliverResult);
        assertThat(deliveredOrder.get("status").asText()).isEqualTo("ENTREGUE");
        assertThat(deliveredOrder.get("payment").get("status").asText()).isEqualTo("PAID");
        assertThat(deliveredOrder.get("payment").get("method").asText()).isEqualTo("CASH");
        assertThat(deliveredOrder.get("loyaltyPointsEarned").asInt()).isEqualTo(4);

        MvcResult customerResult = mockMvc.perform(get("/api/v1/customers/{id}", customerId))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode customerJson = toJson(customerResult);
        assertThat(customerJson.get("loyaltyPoints").asInt()).isEqualTo(4);
    }

    @Test
    void shouldRejectExpressForStandardCustomer() throws Exception {
        Long customerId = createCustomer("Bob", "bob@example.com", null);

        String orderPayload = """
                {
                  "customerId": %d,
                  "deliveryType": "EXPRESS",
                  "items": [
                    {
                      "name": "Lasanha",
                      "unitPrice": 40.00,
                      "quantity": 1
                    }
                  ]
                }
                """.formatted(customerId);

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderPayload))
                .andExpect(status().isUnprocessableEntity());
    }

    private Long createCustomer(String name, String email, String loyaltyTier) throws Exception {
        String payload = loyaltyTier == null
                ? """
                        {
                          "name": "%s",
                          "email": "%s"
                        }
                        """.formatted(name, email)
                : """
                        {
                          "name": "%s",
                          "email": "%s",
                          "loyaltyTier": "%s"
                        }
                        """.formatted(name, email, loyaltyTier);

        MvcResult result = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        return toJson(result).get("id").asLong();
    }

    private JsonNode toJson(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(content);
    }
}
