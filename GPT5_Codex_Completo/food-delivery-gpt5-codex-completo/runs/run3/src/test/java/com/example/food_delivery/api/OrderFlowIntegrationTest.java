package com.example.food_delivery.api;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateOrderAndCompleteDeliveryLifecycle() throws Exception {
        Long customerId = createVipCustomer();

        Long orderId = createOrder(customerId);

        mockMvc.perform(put("/api/v1/orders/" + orderId + "/dispatch"))
                .andExpect(status().isUnprocessableEntity());

        Long jobId = fetchKitchenJobId();

        mockMvc.perform(put("/api/v1/kitchen/jobs/" + jobId + "/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", equalTo("EM_PREPARO")));

        mockMvc.perform(put("/api/v1/kitchen/jobs/" + jobId + "/finish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", equalTo("PRONTO")));

        mockMvc.perform(put("/api/v1/orders/" + orderId + "/dispatch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", equalTo("SAIU_PARA_ENTREGA")));

        mockMvc.perform(put("/api/v1/orders/" + orderId + "/deliver"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", equalTo("ENTREGUE")))
                .andExpect(jsonPath("$.pricing.totalValue", equalTo(51.3)))
                .andExpect(jsonPath("$.pricing.loyaltyPointsEarned", equalTo(5)));

        mockMvc.perform(get("/api/v1/customers/" + customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loyaltyPoints", equalTo(5)));
    }

    private Long createVipCustomer() throws Exception {
        String payload = """
                {
                  \"name\": \"Alice Gourmet\",
                  \"email\": \"alice@example.com\",
                  \"tier\": \"VIP\"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }

    private Long createOrder(Long customerId) throws Exception {
        String payload = objectMapper.writeValueAsString(new OrderPayload(customerId));

        MvcResult result = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.pricing.totalValue", equalTo(51.3)))
                .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }

    private Long fetchKitchenJobId() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/kitchen/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get(0).get("id").asLong();
    }

    private record OrderPayload(Long customerId) {

        public Long getCustomerId() {
            return customerId;
        }

        public String getDeliveryType() {
            return "NORMAL";
        }

        public String getPaymentMethod() {
            return "CASH";
        }

        public int getPointsToRedeem() {
            return 0;
        }

        public List<ItemPayload> getItems() {
            return List.of(new ItemPayload());
        }
    }

    private record ItemPayload() {

        public String getName() {
            return "Burger";
        }

        public BigDecimal getUnitPrice() {
            return BigDecimal.valueOf(25);
        }

        public int getQuantity() {
            return 2;
        }

        public List<ModifierPayload> getModifiers() {
            return List.of(new ModifierPayload());
        }
    }

    private record ModifierPayload() {

        public String getName() {
            return "Extra cheese";
        }

        public BigDecimal getPriceAdjustment() {
            return BigDecimal.valueOf(2);
        }
    }
}
