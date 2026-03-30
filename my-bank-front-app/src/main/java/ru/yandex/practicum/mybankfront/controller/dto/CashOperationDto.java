package ru.yandex.practicum.mybankfront.controller.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CashOperationDto {
    private String status;
    private String message;
    private BigDecimal newBalance;
    private String accountLogin;
}