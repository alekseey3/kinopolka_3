package com.example.kinopolka.jms;

import java.time.Instant;
import java.util.Map;

public class EntityChangeEvent {
    private String action;   // CREATE/UPDATE/DELETE
    private String entity;   // Director/Film
    private Long entityId;
    private Instant occurredAt;
    private Map<String, Object> payload;

    public EntityChangeEvent() {}

    public EntityChangeEvent(String action, String entity, Long entityId, Instant occurredAt, Map<String, Object> payload) {
        this.action = action;
        this.entity = entity;
        this.entityId = entityId;
        this.occurredAt = occurredAt;
        this.payload = payload;
    }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getEntity() { return entity; }
    public void setEntity(String entity) { this.entity = entity; }

    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }

    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }

    public Map<String, Object> getPayload() { return payload; }
    public void setPayload(Map<String, Object> payload) { this.payload = payload; }
}
