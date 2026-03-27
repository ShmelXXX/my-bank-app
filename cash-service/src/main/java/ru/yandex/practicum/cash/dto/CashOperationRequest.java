package ru.yandex.practicum.cash.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CashOperationRequest {
    private String accountLogin;
    private BigDecimal amount;
}