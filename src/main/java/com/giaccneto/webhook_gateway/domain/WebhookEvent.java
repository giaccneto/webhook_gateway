package com.giaccneto.webhook_gateway.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "webhook_events")
public class WebhookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text")
    private String externalId;

    @Column(nullable = false, columnDefinition = "text")
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType eventType;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    @Column(nullable = false)
    private Instant receivedAt;

    protected WebhookEvent() {
    }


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
