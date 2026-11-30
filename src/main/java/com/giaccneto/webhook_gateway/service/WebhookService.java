package com.giaccneto.webhook_gateway.service;


import com.giaccneto.webhook_gateway.domain.WebhookEvent;
import com.giaccneto.webhook_gateway.dto.WebhookRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class WebhookService {

    public WebhookEvent receiveWebhook(WebhookRequest webhookRequest) {

        WebhookEvent event = new WebhookEvent(
                webhookRequest.externalId(), webhookRequest.source(), webhookRequest.eventType(), webhookRequest.payload(), Instant.now(), null);

        return event;

    }
}
