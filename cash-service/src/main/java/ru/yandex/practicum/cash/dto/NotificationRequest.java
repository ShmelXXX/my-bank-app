package ru.yandex.practicum.cash.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class NotificationRequest {
    private String type;          // "deposit", "withdraw"
    private String accountLogin;
    private BigDecimal amount;
    private BigDecimal newBalance;
    private String message;
}