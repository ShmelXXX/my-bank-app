package ru.yandex.practicum.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.notification.dto.NotificationRequest;
import ru.yandex.practicum.notification.model.Notification;
import ru.yandex.practicum.notification.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void sendNotification(NotificationRequest request) {

        String normalizedType = request.getType().toUpperCase();

        String logMessage = formatLogMessage(request, normalizedType);
        // Пишем в лог
        log.info(logMessage);

        // Сохраняем в БД для истории
        Notification notification = new Notification();
        notification.setType(request.getType());
        notification.setAccountLogin(request.getAccountLogin());
        notification.setAmount(request.getAmount());
        notification.setBalanceAfter(request.getNewBalance());
        notification.setToAccount(request.getToAccount());
        notification.setMessage(request.getMessage());
        notification.setCreatedAt(LocalDateTime.now());
        notification.setSent(true);

        notificationRepository.save(notification);

        log.debug("Notification saved to database with id: {}", notification.getId());
    }

    private String formatLogMessage(NotificationRequest request, String type) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String time = LocalDateTime.now().format(formatter);

        return switch (type) {
            case "DEPOSIT" -> String.format("[%s] DEPOSIT: account=%s, amount=%.2f, newBalance=%.2f",
                    time,
                    request.getAccountLogin(),
                    request.getAmount(),
                    request.getNewBalance());
            case "WITHDRAW" -> String.format("[%s] WITHDRAW: account=%s, amount=%.2f, newBalance=%.2f",
                    time,
                    request.getAccountLogin(),
                    request.getAmount(),
                    request.getNewBalance());
            case "TRANSFER_OUT" -> String.format("[%s] TRANSFER_OUT: from=%s, to=%s, amount=%.2f, newBalance=%.2f",
                    time,
                    request.getAccountLogin(),
                    request.getToAccount(),
                    request.getAmount(),
                    request.getNewBalance());
            case "TRANSFER_IN" -> String.format("[%s] TRANSFER_IN: to=%s, from=%s, amount=%.2f, newBalance=%.2f",
                    time,
                    request.getAccountLogin(),
                    request.getToAccount(),
                    request.getAmount(),
                    request.getNewBalance());
            default -> String.format("[%s] %s: account=%s, amount=%.2f",
                    time,
                    type,
                    request.getAccountLogin(),
                    request.getAmount());
        };
    }
}