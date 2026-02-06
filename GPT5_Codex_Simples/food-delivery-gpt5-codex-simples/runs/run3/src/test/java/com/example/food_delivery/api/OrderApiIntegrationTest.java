package com.example.food_delivery.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Fluxo completo de pedido VIP com fidelidade e cozinha")
    void fullOrderFlowForVipCustomer() throws Exception {
                                String customerPayload = """
                                                                {
                                                                        "name": "Maria",
                                                                        "email": "maria@example.com",
                                                                        "loyaltyTier": "VIP_PLUS"
                                                                }
                                                                """;

        String customerResponse = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.loyaltyTier").value("VIP_PLUS"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode customerJson = objectMapper.readTree(customerResponse);
        long customerId = customerJson.get("id").asLong();

        String orderPayload = """
                {
                  "customerId": %d,
                  "deliveryType": "EXPRESS",
                  "paymentMethod": "CASH",
                  "items": [
                    {
                      "name": "Combo Burger",
                      "description": "Hambúrguer especial",
                      "unitPrice": 40.0,
                      "quantity": 1,
                      "modifiers": [
                        {
                          "description": "Extra queijo",
                          "priceChange": 2.0
                        }
                      ]
                    }
                  ],
                  "loyaltyPointsToRedeem": 0
                }
                """.formatted(customerId);

        String orderResponse = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CRIADO"))
                .andExpect(jsonPath("$.deliveryType").value("EXPRESS"))
                .andExpect(jsonPath("$.subtotal").value(42.0))
                .andExpect(jsonPath("$.discountAmount").value(4.2))
                .andExpect(jsonPath("$.shippingFee").value(0.0))
                .andExpect(jsonPath("$.totalAmount").value(37.8))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode orderJson = objectMapper.readTree(orderResponse);
        long orderId = orderJson.get("id").asLong();
        long jobId = orderJson.get("kitchenJob").get("id").asLong();

        mockMvc.perform(get("/api/v1/kitchen/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobs").isArray())
                .andExpect(jsonPath("$.jobs[0].status").value("NA_FILA"));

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
                .andExpect(jsonPath("$.paymentStatus").value("CONFIRMED"));

        String updatedCustomer = mockMvc.perform(get("/api/v1/customers/{id}", customerId))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode updatedCustomerJson = objectMapper.readTree(updatedCustomer);
        assertThat(updatedCustomerJson.get("loyaltyPoints").asInt()).isGreaterThanOrEqualTo(3);
    }

    @Test
    @DisplayName("Impede entrega expressa para cliente básico")
    void preventsExpressDeliveryForBasicCustomer() throws Exception {
        String customerPayload = """
                {
                  "name": "João",
                  "email": "joao@example.com",
                  "loyaltyTier": "BASIC"
                }
                """;

        String customerResponse = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerPayload))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode customerJson = objectMapper.readTree(customerResponse);
        long customerId = customerJson.get("id").asLong();

        String orderPayload = """
                {
                  "customerId": %d,
                  "deliveryType": "EXPRESS",
                  "paymentMethod": "CARD",
                  "items": [
                    {
                      "name": "Pizza",
                      "unitPrice": 50.0,
                      "quantity": 1
                    }
                  ]
                }
                """.formatted(customerId);

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderPayload))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Entregas expressas são permitidas apenas para clientes VIP ou VIP+."));
    }
}
