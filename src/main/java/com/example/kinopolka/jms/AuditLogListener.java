package com.example.kinopolka.jms;

import com.example.kinopolka.model.AuditLog;
import com.example.kinopolka.repository.AuditLogRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AuditLogListener {

    private final ObjectMapper objectMapper;
    private final AuditLogRepository auditLogRepository;

    @Value("${app.jms.topic}")
    private String topic;

    public AuditLogListener(ObjectMapper objectMapper, AuditLogRepository auditLogRepository) {
        this.objectMapper = objectMapper;
        this.auditLogRepository = auditLogRepository;
    }

    @JmsListener(destination = "${app.jms.topic}")
    public void onMessage(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);

            String operation = node.path("operation").asText("UNKNOWN");
            String entityType = node.path("entityType").asText("UNKNOWN");
            JsonNode idNode = node.get("entityId");
            Long entityId = (idNode != null && idNode.isNumber()) ? idNode.asLong() : null;

            AuditLog log = new AuditLog();
            log.setCreatedAt(LocalDateTime.now());
            log.setActionType(operation);
            log.setEntityName(entityType);
            log.setEntityId(entityId);
            log.setDetails(payload);

            auditLogRepository.save(log);
        } catch (Exception e) {
            // чтобы приложение не падало из-за одного плохого сообщения
            throw new RuntimeException("Failed to process audit message: " + payload, e);
        }
    }
}
