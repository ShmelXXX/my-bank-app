package ru.yandex.practicum.cash.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.cash.config.FeignConfig;
import ru.yandex.practicum.cash.dto.AccountDto;

import java.math.BigDecimal;

@FeignClient(name = "accounts-service", url = "${accounts.service.url}", configuration = FeignConfig.class)
public interface AccountsClient {

    @PostMapping("/api/accounts/{login}/deposit")
    AccountDto deposit(@PathVariable String login, @RequestBody BigDecimal amount);

    @PostMapping("/api/accounts/{login}/withdraw")
    AccountDto withdraw(@PathVariable String login, @RequestBody BigDecimal amount);
}