package ru.yandex.practicum.mybankfront.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import ru.yandex.practicum.mybankfront.controller.dto.CashOperationDto;

import java.math.BigDecimal;

@Service
@Slf4j
@RequiredArgsConstructor
public class CashService {

    private final WebClient webClient;

    public CashOperationDto deposit(String login, BigDecimal amount) {
        log.info("=== SENDING DEPOSIT REQUEST for user: {}, amount: {} ===", login, amount);

        CashOperationRequest request = new CashOperationRequest();
        request.setAccountLogin(login);
        request.setAmount(amount);

        try {
            CashOperationDto result = webClient.post()
                    .uri("/api/cash/deposit")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(CashOperationDto.class)
                    .doOnSuccess(res -> log.info("=== DEPOSIT SUCCESS: {} ===", res))
                    .doOnError(error -> log.error("=== DEPOSIT ERROR: {} ===", error.getMessage()))
                    .block();
            return result;
        } catch (WebClientResponseException e) {
            log.error("=== DEPOSIT EXCEPTION: {} ===", e.getResponseBodyAsString());
            throw new RuntimeException("Ошибка при пополнении: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("=== DEPOSIT EXCEPTION: {} ===", e.getMessage());
            throw new RuntimeException("Ошибка при пополнении: " + e.getMessage());
        }
    }

    public CashOperationDto withdraw(String login, BigDecimal amount) {
        log.info("=== SENDING WITHDRAW REQUEST for user: {}, amount: {} ===", login, amount);

        CashOperationRequest request = new CashOperationRequest();
        request.setAccountLogin(login);
        request.setAmount(amount);

        try {
            CashOperationDto result = webClient.post()
                    .uri("/api/cash/withdraw")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(CashOperationDto.class)
                    .doOnSuccess(res -> log.info("=== WITHDRAW SUCCESS: {} ===", res))
                    .doOnError(error -> log.error("=== WITHDRAW ERROR: {} ===", error.getMessage()))
                    .block();
            return result;
        } catch (WebClientResponseException e) {
            log.error("=== WITHDRAW EXCEPTION: {} ===", e.getResponseBodyAsString());
            throw new RuntimeException("Ошибка при снятии: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("=== WITHDRAW EXCEPTION: {} ===", e.getMessage());
            throw new RuntimeException("Ошибка при снятии: " + e.getMessage());
        }
    }

    // Внутренний класс для запроса (он нужен)
    @lombok.Data
    public static class CashOperationRequest {
        private String accountLogin;
        private BigDecimal amount;
    }

    // УДАЛЯЕМ внутренний класс CashOperationDto - он теперь в controller.dto
}