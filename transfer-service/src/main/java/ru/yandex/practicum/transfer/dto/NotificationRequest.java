package ru.yandex.practicum.transfer.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class NotificationRequest {
    private String type;
    private String accountLogin;
    private BigDecimal amount;
    private BigDecimal newBalance;
    private String toAccount;
    private String message;
    private LocalDateTime timestamp;
}