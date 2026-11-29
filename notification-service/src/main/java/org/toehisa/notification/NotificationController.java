package org.toehisa.notification;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * NotificationController - принимает сообщения и из Kafka-топика user-events, и по HTTP-запросу POST /api/notifications
 * */


@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final MailService mailService;

    public NotificationController(MailService mailService) {
        this.mailService = mailService;
    }

    @PostMapping
    public void sendManually(@RequestBody NotificationRequest request) {
        mailService.sendNotification(request.email(), request.operation());
    }

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void handleUserEvent(String message) {
        String[] parts = message.split(":", 2);
        if (parts.length == 2) {
            mailService.sendNotification(parts[1], parts[0]);
        }
    }

    public record NotificationRequest(String email, String operation) {
    }
}