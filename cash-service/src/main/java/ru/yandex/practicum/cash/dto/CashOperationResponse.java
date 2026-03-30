package ru.yandex.practicum.cash.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CashOperationResponse {
    private String status;
    private String message;
    private BigDecimal newBalance;
    private String accountLogin;
}