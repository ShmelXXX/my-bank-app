package ru.yandex.practicum.transfer.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransferResponse {
    private Long transferId;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String description;
    private String status;
    private String message;
    private LocalDateTime timestamp;
    private BigDecimal newBalance;
}