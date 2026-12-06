package com.giaccneto.webhook_gateway.repository;

import com.giaccneto.webhook_gateway.domain.WebhookEvent;
import org.aspectj.weaver.ast.And;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, Long> {


    Optional<WebhookEvent> findBySourceAndExternalId(String source, String externalId);
}
