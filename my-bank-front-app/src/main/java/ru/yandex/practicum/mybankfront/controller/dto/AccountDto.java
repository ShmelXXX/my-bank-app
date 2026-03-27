package ru.yandex.practicum.mybankfront.controller.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AccountDto {
    private Long id;
    private String login;
    private String name;
    private LocalDate birthDate;
    private BigDecimal balance;
}