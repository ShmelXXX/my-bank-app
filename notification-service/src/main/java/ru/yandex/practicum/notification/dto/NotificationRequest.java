package ru.yandex.practicum.notification.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class NotificationRequest {
    private String type;           // DEPOSIT, WITHDRAW, TRANSFER
    private String accountLogin;
    private BigDecimal amount;
    private BigDecimal newBalance;
    private String toAccount;      // для переводов
    private String message;
    private LocalDateTime timestamp;
}