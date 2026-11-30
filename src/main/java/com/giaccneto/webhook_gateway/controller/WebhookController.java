package com.giaccneto.webhook_gateway.controller;


import com.giaccneto.webhook_gateway.domain.WebhookEvent;
import com.giaccneto.webhook_gateway.dto.WebhookRequest;
import com.giaccneto.webhook_gateway.dto.WebhookResponse;
import com.giaccneto.webhook_gateway.service.WebhookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhooks")
public class WebhookController {

    private final WebhookService webhookService;

    public WebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping
    public ResponseEntity<WebhookResponse> receiveWebhook(@RequestBody @Valid WebhookRequest webhookRequest) {


        WebhookEvent event = webhookService.receiveWebhook(webhookRequest);
        WebhookResponse response = new WebhookResponse(
                event.getExternalId(),
                event.getSource(),
                event.getEventType(),
                event.getReceivedAt(),
                "Webhook received"
        );

        return ResponseEntity.ok(response);
    }

}

