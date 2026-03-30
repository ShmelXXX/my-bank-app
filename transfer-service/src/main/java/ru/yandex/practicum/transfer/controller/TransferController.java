package ru.yandex.practicum.transfer.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.transfer.dto.TransferRequest;
import ru.yandex.practicum.transfer.dto.TransferResponse;
import ru.yandex.practicum.transfer.exception.InsufficientFundsException;
import ru.yandex.practicum.transfer.exception.TransferException;
import ru.yandex.practicum.transfer.service.TransferService;

import java.util.List;

@RestController
@RequestMapping("/api/transfer")
@RequiredArgsConstructor
@Slf4j
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    public ResponseEntity<?> transfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        log.info("Transfer request: {} -> {}, amount: {}",
                request.getFromAccount(), request.getToAccount(), request.getAmount());

        try {
            String username = jwt.getClaimAsString("preferred_username");
            TransferResponse response = transferService.transfer(request, username);
            return ResponseEntity.ok(response);
        } catch (InsufficientFundsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage(), "INSUFFICIENT_FUNDS"));
        } catch (TransferException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage(), "TRANSFER_ERROR"));
        } catch (Exception e) {
            log.error("Unexpected error during transfer", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Внутренняя ошибка сервера", "INTERNAL_ERROR"));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory(@AuthenticationPrincipal Jwt jwt) {
        try {
            String username = jwt.getClaimAsString("preferred_username");
            List<TransferResponse> history = transferService.getTransferHistory(username);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            log.error("Error getting transfer history", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Ошибка получения истории", "HISTORY_ERROR"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTransferById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String username = jwt.getClaimAsString("preferred_username");
            TransferResponse transfer = transferService.getTransferById(id);

            // Проверка, что пользователь имеет доступ к этому переводу
            if (!transfer.getFromAccount().equals(username) &&
                    !transfer.getToAccount().equals(username)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ErrorResponse("Нет доступа к этому переводу", "ACCESS_DENIED"));
            }

            return ResponseEntity.ok(transfer);
        } catch (TransferException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage(), "NOT_FOUND"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Ошибка получения перевода", "ERROR"));
        }
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientFunds(InsufficientFundsException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(e.getMessage(), "INSUFFICIENT_FUNDS"));
    }

    @ExceptionHandler(TransferException.class)
    public ResponseEntity<ErrorResponse> handleTransferException(TransferException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(e.getMessage(), "TRANSFER_ERROR"));
    }

    record ErrorResponse(String message, String code) {}
}