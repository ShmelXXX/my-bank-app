package ru.yandex.practicum.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.notification.model.Notification;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByAccountLoginOrderByCreatedAtDesc(String accountLogin);
    List<Notification> findBySentFalse();
}