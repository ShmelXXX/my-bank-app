package ru.yandex.practicum.accounts.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public AccountDto getAccountByLogin(@PathVariable String login) {
        return accountService.getAccountByLogin(login);
    }

    @PutMapping("/{login}")
    public AccountDto updateAccount(@PathVariable String login, @RequestBody AccountDto accountDto) {
        return accountService.updateAccount(login, accountDto);
    }

    @PostMapping("/{login}/deposit")
    public AccountDto deposit(@PathVariable String login, @RequestBody BigDecimal amount) {
        return accountService.deposit(login, amount);
    }

    @PostMapping("/{login}/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable String login, @RequestBody BigDecimal amount) {
        try {
            AccountDto result = accountService.withdraw(login, amount);
            return ResponseEntity.ok(result);
        } catch (InsufficientFundsException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("status", "400");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("status", "500");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}