package com.giaccneto.webhook_gateway.controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class WebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void shouldReceiveValidWebhook() throws Exception {

        String json = """
                {
                    "externalId": "evt-001",
                    "source": "payment-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_APPROVED"
                }
                """;
        mockMvc.perform(post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.externalId").value("evt-001"))
                .andExpect(jsonPath("$.source").value("payment-system"))
                .andExpect(jsonPath("$.eventType").value("PAYMENT_APPROVED"))
                .andExpect(jsonPath("$.message").value("Webhook received"))
                .andExpect(jsonPath("$.receivedAt").exists())
                .andExpect(jsonPath("$.payload").doesNotHaveJsonPath());

    }

    @Test
    public void shouldRejectInvalidExternalId() throws Exception {

        String json = """
                {
                    "externalId": "",
                    "source": "payment-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_APPROVED"
                }
                """;
        mockMvc.perform(post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.externalId").value("must not be blank"))
                .andExpect(jsonPath("$.payload").doesNotHaveJsonPath());

    }

    @Test
    public void shouldRejectMultipleInvalidFields() throws Exception {
        String json = """
                        {
                    "externalId": "",
                    "source": "",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_APPROVED"
                        }
                """;
        mockMvc.perform(post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.externalId").value("must not be blank"))
                .andExpect(jsonPath("$.source").value("must not be blank"))
                .andExpect(jsonPath("$.payload").doesNotHaveJsonPath());

    }

    @Test
    public void shouldRejectUnsupportedEventType() throws Exception {
        String json = """
                        {
                    "externalId": "evt-001",
                    "source": "payment-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_UNKNOWN"
                        }
                """;

        mockMvc.perform(post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid request body or unsupported field value"));

    }

    @Test
    public void shouldRejectMalformedJson() throws Exception {
        String json = """
                                {
                                "externalId": "evt-001"
                                "source": "payment-system"
                                 }
                """;
        mockMvc.perform(post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid request body or unsupported field value"));
    }

}
