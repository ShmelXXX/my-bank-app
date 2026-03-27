package ru.yandex.practicum.notification.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.notification.dto.NotificationRequest;
import ru.yandex.practicum.notification.model.Notification;
import ru.yandex.practicum.notification.service.NotificationService;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<?> sendNotification(@RequestBody NotificationRequest request) {
        log.info("📨 Received notification request: type={}, account={}, amount={}",
                request.getType(), request.getAccountLogin(), request.getAmount());

        try {
            notificationService.sendNotification(request);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("ERROR sending notification", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send notification");
        }
    }

    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications() {
        return ResponseEntity.ok(List.of());
    }
}