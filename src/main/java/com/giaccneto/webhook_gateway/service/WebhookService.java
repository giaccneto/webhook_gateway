package com.giaccneto.webhook_gateway.service;


import com.giaccneto.webhook_gateway.domain.WebhookEvent;
import com.giaccneto.webhook_gateway.dto.WebhookRequest;
import com.giaccneto.webhook_gateway.exception.WebhookConflictException;
import com.giaccneto.webhook_gateway.exception.WebhookNotFoundException;
import com.giaccneto.webhook_gateway.repository.WebhookEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class WebhookService {

    private final WebhookEventRepository webhookEventRepository;

    public WebhookService(WebhookEventRepository webhookEventRepository) {
        this.webhookEventRepository = webhookEventRepository;

    }

    @Transactional
    public WebhookEvent receiveWebhook(WebhookRequest webhookRequest) {

        Optional<WebhookEvent> existingEvent = webhookEventRepository
                .findBySourceAndExternalId(
                        webhookRequest.source(),
                        webhookRequest.externalId()
                );

        if (existingEvent.isPresent()) {
            WebhookEvent eventFound = existingEvent.get();

            boolean samePayload = webhookRequest.payload()
                    .equals(eventFound.getPayload());
            boolean sameEventType = webhookRequest.eventType()
                    .equals(eventFound.getEventType());

            if (samePayload && sameEventType) {
                return eventFound;
            }
            throw new WebhookConflictException(
                    "Webhook already exists with different content"
            );

        }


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


    public WebhookEvent findById(long id) {
        return webhookEventRepository.findById(id).orElseThrow(
                () -> new WebhookNotFoundException("Webhook not found with id: " + id));
    }
}
