package com.giaccneto.webhook_gateway.dto;

import com.giaccneto.webhook_gateway.domain.EventType;

import java.time.Instant;

public record WebhookResponse(

    String externalId,
    String source,
    EventType eventType,
    Instant receivedAt,
    String message
    ) {
}
