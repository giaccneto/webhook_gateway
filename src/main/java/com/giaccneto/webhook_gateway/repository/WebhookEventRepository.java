package com.giaccneto.webhook_gateway.repository;

import com.giaccneto.webhook_gateway.domain.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, Long> {
}
