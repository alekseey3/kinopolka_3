package com.example.kinopolka.jms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class EmailNotificationListener {

    private final ObjectMapper objectMapper;
    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String mailFrom;

    @Value("${app.notify.emails}")
    private String notifyEmails;

    public EmailNotificationListener(ObjectMapper objectMapper, JavaMailSender mailSender) {
        this.objectMapper = objectMapper;
        this.mailSender = mailSender;
    }

    @JmsListener(destination = "${app.jms.topic}")
    public void onMessage(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String operation = node.path("operation").asText("");
            String entityType = node.path("entityType").asText("");
            String entityId = node.path("entityId").asText("");

            // УСЛОВИЕ ДЛЯ ЗАЧЁТА: уведомляем только при DELETE
            if (!"DELETE".equalsIgnoreCase(operation)) {
                return;
            }

            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(Arrays.stream(notifyEmails.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new));

            msg.setSubject("Kinopolka: удаление сущности");
            msg.setText(
                    "Произошло удаление.\n\n" +
                            "Entity: " + entityType + "\n" +
                            "ID: " + entityId + "\n\n" +
                            "Payload:\n" + payload
            );

            mailSender.send(msg);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send notification email", e);
        }
    }
}
