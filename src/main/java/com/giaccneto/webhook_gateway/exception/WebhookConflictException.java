package com.giaccneto.webhook_gateway.exception;

public class WebhookConflictException extends RuntimeException {
    public WebhookConflictException(String message) {
        super(message);
    }
}
