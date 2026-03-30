package ru.yandex.practicum.transfer.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.transfer.dto.NotificationRequest;

@FeignClient(name = "notification-service", url = "${notification.service.url:http://notification-service:8086}")
public interface NotificationsClient {

    @PostMapping("/api/notifications/send")
    void sendNotification(@RequestBody NotificationRequest notification);
}