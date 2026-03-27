package ru.yandex.practicum.mybankfront.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import ru.yandex.practicum.mybankfront.controller.dto.AccountDto;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountsService {

    private final WebClient webClient;

    public AccountDto getCurrentUserAccount(String login) {
        log.info("=== SENDING REQUEST TO GATEWAY for user: {} ===", login);
        try {
            AccountDto result = webClient.get()
                    .uri("/api/accounts/{login}", login)
                    .retrieve()
                    .bodyToMono(AccountDto.class)
                    .doOnSuccess(res -> log.info("=== RESPONSE SUCCESS: {} ===", res))
                    .doOnError(error -> log.error("=== RESPONSE ERROR: {} ===", error.getMessage()))
                    .block();
            return result;
        } catch (Exception e) {
            log.error("=== EXCEPTION: {} ===", e.getMessage());
            throw e;
        }
    }

    public List<AccountDto> getAllOtherAccounts(String currentLogin) {
        return webClient.get()
                .uri("/api/accounts")
                .retrieve()
                .bodyToFlux(AccountDto.class)
                .filter(account -> !account.getLogin().equals(currentLogin))
                .collectList()
                .block();
    }

    public AccountDto updateAccount(String login, String name, LocalDate birthDate) {
        AccountDto updateDto = new AccountDto();
        updateDto.setName(name);
        updateDto.setBirthDate(birthDate);

        return webClient.put()
                .uri("/api/accounts/{login}", login)
                .bodyValue(updateDto)
                .retrieve()
                .bodyToMono(AccountDto.class)
                .block();
    }
}