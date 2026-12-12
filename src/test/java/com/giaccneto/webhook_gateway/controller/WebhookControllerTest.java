package com.giaccneto.webhook_gateway.controller;

import com.giaccneto.webhook_gateway.domain.EventType;
import com.giaccneto.webhook_gateway.domain.WebhookEvent;
import com.giaccneto.webhook_gateway.repository.WebhookEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class WebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WebhookEventRepository webhookEventRepository;

    @BeforeEach
    void clearEvents() {
        webhookEventRepository.deleteAll();
    }

    @ParameterizedTest
    @EnumSource(EventType.class)
    public void shouldReceiveAndPersistValidWebhook(EventType eventType) throws Exception {

        Instant beforeRequest = Instant.now().truncatedTo(ChronoUnit.MICROS);
        String json = """
                {
                    "externalId": "evt-001",
                    "source": "payment-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "%s"
                }
                """.formatted(eventType);
        mockMvc.perform(post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.externalId").value("evt-001"))
                .andExpect(jsonPath("$.source").value("payment-system"))
                .andExpect(jsonPath("$.eventType").value(eventType.name()))
                .andExpect(jsonPath("$.message").value("Webhook received"))
                .andExpect(jsonPath("$.receivedAt").exists())
                .andExpect(jsonPath("$.payload").doesNotHaveJsonPath());

        WebhookEvent event = onlyPersistedEvent();
        assertNotNull(event.getId());
        assertEquals("evt-001", event.getExternalId());
        assertEquals("payment-system", event.getSource());
        assertEquals(eventType, event.getEventType());
        assertEquals("{\"amount\":150.00}", event.getPayload());
        assertNotNull(event.getReceivedAt());
        assertFalse(event.getReceivedAt().isBefore(beforeRequest));
        assertFalse(event.getReceivedAt().isAfter(Instant.now()));
    }

    @Test
    public void shouldPersistLongFieldsWithoutTruncation() throws Exception {
        String externalId = "e".repeat(300);
        String source = "s".repeat(300);
        String payload = "p".repeat(10_000);
        String json = """
                {
                    "externalId": "%s",
                    "source": "%s",
                    "payload": "%s",
                    "eventType": "PAYMENT_APPROVED"
                }
                """.formatted(externalId, source, payload);

        mockMvc.perform(post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.externalId").value(externalId))
                .andExpect(jsonPath("$.source").value(source))
                .andExpect(jsonPath("$.payload").doesNotHaveJsonPath());

        WebhookEvent event = onlyPersistedEvent();
        assertEquals(externalId, event.getExternalId());
        assertEquals(source, event.getSource());
        assertEquals(payload, event.getPayload());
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

        assertEquals(0, webhookEventRepository.count());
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

        assertEquals(0, webhookEventRepository.count());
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

        assertEquals(0, webhookEventRepository.count());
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

        assertEquals(0, webhookEventRepository.count());
    }

    private WebhookEvent onlyPersistedEvent() {
        List<WebhookEvent> events = webhookEventRepository.findAll();
        assertEquals(1, events.size());
        return events.get(0);
    }

    @Test
    public void shouldFindWebhookById() throws Exception {

        //criando o evento
        WebhookEvent event = new WebhookEvent("evt-001",
                "payment-system",
                EventType.PAYMENT_APPROVED,
                "{\"amount\":150.00}",
                Instant.now(),
                null);

        //persistindo no banco
        WebhookEvent savedEvent = webhookEventRepository.save(event);
        //recupera o id
        Long id = savedEvent.getId();

        //requisição get com o mocMvc logo a verificação com o JsonPath
        mockMvc.perform(get("/webhooks/{id}", id))
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.externalId")
                        .value("evt-001"))
                .andExpect(jsonPath("$.source").value("payment-system"))
                .andExpect(jsonPath("$.payload").doesNotHaveJsonPath())// não tem payload na resposta
                .andExpect(jsonPath("$.eventType").value("PAYMENT_APPROVED"))
                .andExpect(jsonPath("$.receivedAt").exists())
                .andExpect(jsonPath("$.message").value("Webhook found"));
        assertEquals(1, webhookEventRepository.count());//conta os registros do banco
    }

    @Test
    void shouldRejectUnknownWebhookId() throws Exception {

        // Arrange
        Long id = 9999L;

        // Act
        mockMvc.perform(get("/webhooks/{id}", id))
                .andExpect(status()
                        .isNotFound())
                .andExpect(jsonPath("$.error").value("Webhook not found with id: " + id));
                assertEquals(0, webhookEventRepository.count());
    }

    @Test
    void shouldNotPersistDuplicateWebhook() throws Exception {

        // Arrange
        String json = """
                {
                    "externalId": "evt-001",
                    "source": "payment-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_APPROVED"
                }
                """;

        // Act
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

        // Assert
        assertEquals(1,webhookEventRepository.count());
    }

    @Test
    void shouldAcceptSameExternalIdFromDifferentSources()
            throws Exception {

        // Arrange
        String json1 = """
                {
                    "externalId": "evt-001",
                    "source": "payment-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_APPROVED"
                }
                """;
        String json2 = """
                {
                    "externalId": "evt-001",
                    "source": "banking-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_APPROVED"
                }
                """;

        // Act
        mockMvc.perform(post("/webhooks")
                        .contentType(MediaType.APPLICATION_JSON)
                .content(json1))
        .andExpect(status().isOk());

        mockMvc.perform(post("/webhooks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json2))
                .andExpect(status().isOk());

        // Assert
        long totalEvents = webhookEventRepository.count();
        assertEquals(2L, totalEvents);

    }

    @Test
    void shouldRejectWebhookWithDifferentEventType()
            throws Exception {

        // Arrange
        String json1 = """
                {
                    "externalId": "evt-001",
                    "source": "payment-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_APPROVED"
                }
                """;
        String json2 = """
                {
                    "externalId": "evt-001",
                    "source": "payment-system",
                    "payload": "{\\"amount\\":150.00}",
                    "eventType": "PAYMENT_DECLINED"
                }
                """;
        // Act
        mockMvc.perform(post("/webhooks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json1))
                .andExpect(status().isOk()
        );
        mockMvc.perform(post("/webhooks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json2))
                .andExpect(status().isConflict())
                        .andExpect(jsonPath("$.error")
                                .value("Webhook already exists with different content"));


        // Assert
        long totalEvents = webhookEventRepository.count();
        assertEquals(1L, totalEvents);

        Optional<WebhookEvent> event = webhookEventRepository
                .findBySourceAndExternalId("payment-system", "evt-001");

        WebhookEvent savedEvent = event.orElseThrow();

        EventType originalEventType = savedEvent.getEventType();

        assertEquals(EventType.PAYMENT_APPROVED, originalEventType);


    }



}
