package org.toehisa.notification;

import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


/**
 * MailService - формирует письмо и отправляет через JavaMailSender
 * */
@Service
public class MailService {

    private final JavaMailSender mailSender;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendNotification(String email, String operation) {
        String text = switch (operation.toUpperCase()) {
            case "CREATE" -> "Ваш аккаунт на сайте был успешно создан.";
            case "DELETE" -> "Ваш аккаунт был удалён.";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неизвестная операция: " + operation);
        };

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("noreply@mysite.ru");
        message.setTo(email);
        message.setSubject("Уведомление об аккаунте");
        message.setText(text);

        mailSender.send(message);
    }
}