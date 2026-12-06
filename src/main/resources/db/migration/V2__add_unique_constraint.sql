ALTER TABLE webhook_events
    ADD CONSTRAINT uk_webhook_events_source_external_id
        UNIQUE (source, external_id);