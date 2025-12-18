package com.example.kinopolka.jms;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;

@Component
public class EntityEventPublisher {

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.jms.topic}")
    private String topic;

    public EntityEventPublisher(JmsTemplate jmsTemplate, ObjectMapper objectMapper) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(String operation, String entityType, Long entityId, Map<String, Object> details) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("operation", operation);
            root.put("entityType", entityType);
            if (entityId != null) root.put("entityId", entityId);
            root.put("timestamp", OffsetDateTime.now().toString());
            root.set("details", objectMapper.valueToTree(details));

            String json = objectMapper.writeValueAsString(root);
            jmsTemplate.convertAndSend(topic, json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish JMS event", e);
        }
    }
}
