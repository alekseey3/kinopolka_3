package com.example.kinopolka.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name="action_type", nullable = false, length = 20)
    private String actionType; // CREATE / UPDATE / DELETE

    @Column(name="entity_name", nullable = false, length = 100)
    private String entityName; // Director / Film

    @Column(name="entity_id")
    private Long entityId;

    @Column(name="details", columnDefinition = "text")
    private String details; // весь JSON события

    public AuditLog() {}

    public Long getId() { return id; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getEntityName() { return entityName; }
    public void setEntityName(String entityName) { this.entityName = entityName; }

    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
