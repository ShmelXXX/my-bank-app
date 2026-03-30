package ru.yandex.practicum.accounts.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.accounts.dto.AccountDto;
import ru.yandex.practicum.accounts.exception.InsufficientFundsException;
import ru.yandex.practicum.accounts.service.AccountService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDto createAccount(@RequestBody AccountDto accountDto) {
        return accountService.createAccount(accountDto);
    }

    @GetMapping
    public List<AccountDto> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/{login}")
    public ResponseEntity<?> getAccountByLogin(
            @PathVariable String login,
            @AuthenticationPrincipal Jwt jwt) {

        // Проверяем, что пользователь запрашивает свой счет
        String username = jwt.getClaimAsString("preferred_username");
        if (!username.equals(login)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Вы можете просматривать только свой счет");
        }

        AccountDto account = accountService.getAccountByLogin(login);
        return ResponseEntity.ok(account);
    }

    @PutMapping("/{login}")
    public ResponseEntity<?> updateAccount(
            @PathVariable String login,
            @RequestBody AccountDto accountDto,
            @AuthenticationPrincipal Jwt jwt) {

        // Проверяем, что пользователь обновляет свой счет
        String username = jwt.getClaimAsString("preferred_username");
        if (!username.equals(login)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Вы можете редактировать только свой счет");
        }

        AccountDto updated = accountService.updateAccount(login, accountDto);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{login}/deposit")
    public ResponseEntity<?> deposit(
            @PathVariable String login,
            @RequestBody BigDecimal amount,
            @AuthenticationPrincipal Jwt jwt) {

        // Проверяем, что пользователь пополняет свой счет
        String username = jwt.getClaimAsString("preferred_username");
        if (!username.equals(login)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Вы можете пополнять только свой счет");
        }

        AccountDto result = accountService.deposit(login, amount);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{login}/withdraw")
    public ResponseEntity<?> withdraw(
            @PathVariable String login,
            @RequestBody BigDecimal amount,
            @AuthenticationPrincipal Jwt jwt) {

        // Проверяем, что пользователь снимает со своего счета
        String username = jwt.getClaimAsString("preferred_username");
        if (!username.equals(login)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Вы можете снимать средства только со своего счета");
        }

        try {
            AccountDto result = accountService.withdraw(login, amount);
            return ResponseEntity.ok(result);
        } catch (InsufficientFundsException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("status", "400");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    // для переводов
    @PostMapping("/{login}/transfer/deposit")
    public ResponseEntity<?> transferDeposit(
            @PathVariable String login,
            @RequestBody BigDecimal amount) {
        try {
            AccountDto result = accountService.deposit(login, amount);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // для переводов
    @PostMapping("/{login}/transfer/withdraw")
    public ResponseEntity<?> transferWithdraw(
            @PathVariable String login,
            @RequestBody BigDecimal amount) {
        try {
            AccountDto result = accountService.withdraw(login, amount);
            return ResponseEntity.ok(result);
        } catch (InsufficientFundsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}