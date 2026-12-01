package com.giaccneto.webhook_gateway.service;

import com.giaccneto.webhook_gateway.WebhookGatewayApplication;
import com.giaccneto.webhook_gateway.domain.EventType;
import com.giaccneto.webhook_gateway.domain.WebhookEvent;
import com.giaccneto.webhook_gateway.dto.WebhookRequest;
import com.giaccneto.webhook_gateway.repository.WebhookEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class WebhookPersistenceTest {

    @TempDir
    Path databaseDirectory;

    @Test
    void shouldRetainWebhookAfterApplicationRestart() {
        String databaseUrl = "jdbc:h2:file:" + databaseDirectory.resolve("webhook-gateway")
                .toAbsolutePath().toString().replace('\\', '/');
        WebhookRequest request = new WebhookRequest(
                "evt-restart", "payment-system", "{\"amount\":150.00}", EventType.REFUND_COMPLETED
        );
        Long eventId;

        try (ConfigurableApplicationContext context = startApplication(databaseUrl)) {
            WebhookEvent event = context.getBean(WebhookService.class).receiveWebhook(request);
            eventId = event.getId();
            assertNotNull(eventId);
        }

        try (ConfigurableApplicationContext context = startApplication(databaseUrl)) {
            WebhookEventRepository repository = context.getBean(WebhookEventRepository.class);
            WebhookEvent event = repository.findById(eventId).orElseThrow();

            assertEquals(1, repository.count());
            assertEquals(request.externalId(), event.getExternalId());
            assertEquals(request.source(), event.getSource());
            assertEquals(request.eventType(), event.getEventType());
            assertEquals(request.payload(), event.getPayload());
            assertNotNull(event.getReceivedAt());
        }
    }

    private ConfigurableApplicationContext startApplication(String databaseUrl) {
        return new SpringApplicationBuilder(WebhookGatewayApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=" + databaseUrl, "--spring.main.banner-mode=off");
    }
}
