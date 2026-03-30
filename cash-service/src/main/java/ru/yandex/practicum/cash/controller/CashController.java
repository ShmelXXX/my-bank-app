package ru.yandex.practicum.cash.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.cash.dto.CashOperationRequest;
import ru.yandex.practicum.cash.dto.CashOperationResponse;
import ru.yandex.practicum.cash.service.CashService;

@RestController
@RequestMapping("/api/cash")
@RequiredArgsConstructor
@Slf4j
public class CashController {

    private final CashService cashService;

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(
            @RequestBody CashOperationRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        // Получаем логин из JWT токена и проверяем, что пользователь пытается
        // пополнить свой счет
        String username = jwt.getClaimAsString("preferred_username");
        if (!username.equals(request.getAccountLogin())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Вы можете пополнять только свой счет");
        }

        try {
            CashOperationResponse response = cashService.deposit(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Ошибка: " + e.getMessage());
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(
            @RequestBody CashOperationRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        log.info("Withdraw request received: {}", request);

        // Получаем логин из JWT токена и проверяем, что пользователь пытается
        // снять средства со своего счета
        String username = jwt.getClaimAsString("preferred_username");
        if (!username.equals(request.getAccountLogin())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Вы можете снимать средства только со своего счета");
        }

        try {
            CashOperationResponse response = cashService.withdraw(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Ошибка: " + e.getMessage());
        }
    }
}