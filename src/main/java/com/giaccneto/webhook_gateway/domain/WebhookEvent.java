package com.giaccneto.webhook_gateway.domain;

import java.time.Instant;

public class WebhookEvent {

    private final Long id;
    private final String externalId;
    private final String source;
    private final EventType eventType;
    private final String payload;
    private final Instant receivedAt;


    private void validate(String value, String fieldName){

        if (value == null || value.isBlank()){
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
    }
    private void validateNotNull(Object value, String fieldName){
        if (value == null){
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
    }

    public WebhookEvent(String externalId, String source, EventType eventType, String payload, Instant receivedAt, Long id) {

        validate(externalId, "externalId");
        this.externalId = externalId;

        validate(source, "source");
        this.source = source;

        validateNotNull(eventType, "eventType");
        this.eventType = eventType;

        validate(payload, "payload");
        this.payload = payload;

        validateNotNull(receivedAt, "receivedAt");
        this.receivedAt = receivedAt;

        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public String getPayload() {
        return payload;
    }


    public EventType getEventType() {
        return eventType;
    }

    public String getSource() {
        return source;
    }

    public String getExternalId() {
        return externalId;
    }
}
