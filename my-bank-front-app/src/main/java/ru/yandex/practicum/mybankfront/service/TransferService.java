package ru.yandex.practicum.mybankfront.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import ru.yandex.practicum.mybankfront.controller.dto.TransferRequest;
import ru.yandex.practicum.mybankfront.controller.dto.TransferResponse;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransferService {

    private final WebClient webClient;

    public TransferResponse transfer(TransferRequest request) {
        log.info("=== SENDING TRANSFER REQUEST: {} -> {}, amount: {} ===",
                request.getFromAccount(), request.getToAccount(), request.getAmount());

        try {
            TransferResponse result = webClient.post()
                    .uri("/api/transfer")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(TransferResponse.class)
                    .doOnSuccess(res -> log.info("=== TRANSFER SUCCESS: {} ===", res))
                    .doOnError(error -> log.error("=== TRANSFER ERROR: {} ===", error.getMessage()))
                    .block();
            return result;
        } catch (Exception e) {
            log.error("=== TRANSFER EXCEPTION: {} ===", e.getMessage());
            throw new RuntimeException("Ошибка при переводе: " + e.getMessage());
        }
    }
}