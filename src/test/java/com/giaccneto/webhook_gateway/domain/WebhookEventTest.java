package com.giaccneto.webhook_gateway.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WebhookEventTest {

    //Os testes tem tres fases AAA - a primeira Arrange
    Long id = 1L;
    String externalId = "externalId-01";
    String source = "source-01";
    EventType eventType = EventType.PAYMENT_APPROVED;
    String payload = "payload-01";
    Instant receivedAt = Instant.now();


    // Segunda fase Act
    WebhookEvent webhookEvent = new WebhookEvent(externalId, source, eventType, payload, receivedAt, id);

    // Terceira fase Assert
    @Test
    void shouldCreateValidWebhookEvent() {
        assertEquals(externalId, webhookEvent.getExternalId());
        assertEquals(source, webhookEvent.getSource());
        assertEquals(eventType, webhookEvent.getEventType());
        assertEquals(payload, webhookEvent.getPayload());
        assertEquals(receivedAt, webhookEvent.getReceivedAt());
        assertEquals(id, webhookEvent.getId());
    }

    @Test
    void shouldRejectNullEventType() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new WebhookEvent(externalId, source, null, payload, receivedAt, id);
        });
        assertEquals("eventType cannot be null", exception.getMessage());
    }

    @Test
    void shouldRejectNullReceivedAt() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new WebhookEvent(externalId, source, eventType, payload, null, id);
        });

        //Esta linha confere se a mensagem é a mesma que foi passada na exception

        assertEquals("receivedAt cannot be null", exception.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void shouldRejectInvalidExternalId(String invalidId) {

        // Esta parte verifica todas as possibilidades sem precisar repetir codigo
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new WebhookEvent(invalidId, source, eventType, payload, receivedAt, id);
        });
        assertEquals("externalId cannot be null or blank", exception.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void shouldRejectInvalidSource(String invalidSource) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new WebhookEvent(externalId, invalidSource, eventType, payload, receivedAt, id);
        });
        assertEquals("source cannot be null or blank", exception.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void shouldRejectInvalidPayload(String invalidPayload) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new WebhookEvent(externalId, source, eventType, invalidPayload, receivedAt, id);
        });
        assertEquals("payload cannot be null or blank", exception.getMessage());
    }


//    @Test            Aqui seriam testes separados
//    void shouldRejectEmptyExternalId(){
//        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,() ->{
//            new WebhookEvent("", source, eventType, payload, receivedAt, id);
//        });
//        assertEquals("externalId cannot be null or blank", exception.getMessage());
//    }
//    @Test
//    void shouldRejectBlankExternalId(){
//        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,() ->{
//           new WebhookEvent(" ", source, eventType, payload, receivedAt, id);
//        });
//        assertEquals("externalId cannot be null or blank", exception.getMessage());
//    }
}
