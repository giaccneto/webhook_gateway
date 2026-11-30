package com.giaccneto.webhook_gateway.dto;

import com.giaccneto.webhook_gateway.domain.EventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WebhookRequest(
        @NotBlank String externalId,
        @NotBlank String source,
        @NotBlank String payload,
        @NotNull EventType eventType
) {
}
