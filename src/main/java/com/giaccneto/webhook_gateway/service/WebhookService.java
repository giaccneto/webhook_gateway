package com.giaccneto.webhook_gateway.service;


import com.giaccneto.webhook_gateway.domain.WebhookEvent;
import com.giaccneto.webhook_gateway.dto.WebhookRequest;
import com.giaccneto.webhook_gateway.repository.WebhookEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class WebhookService {

    private final WebhookEventRepository webhookEventRepository;

    public WebhookService(WebhookEventRepository webhookEventRepository) {
        this.webhookEventRepository = webhookEventRepository;
    }

    @Transactional
    public WebhookEvent receiveWebhook(WebhookRequest webhookRequest) {

        WebhookEvent event = new WebhookEvent(
                webhookRequest.externalId(),
                webhookRequest.source(),
                webhookRequest.eventType(),
                webhookRequest.payload(),
                Instant.now(),
                null
        );

        return webhookEventRepository.save(event);
    }
}
