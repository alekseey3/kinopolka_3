package com.example.kinopolka.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmailSender {

    private final JavaMailSender mailSender;

    @Value("${app.notify.emails:}")
    private String recipients;

    @Value("${app.mail.from:kinopolka@localhost}")
    private String from;

    public EmailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void send(String subject, String text) {
        List<String> to = Arrays.stream(recipients.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());

        if (to.isEmpty()) return;

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to.toArray(new String[0]));
        msg.setSubject(subject);
        msg.setText(text);

        mailSender.send(msg);
    }
}
