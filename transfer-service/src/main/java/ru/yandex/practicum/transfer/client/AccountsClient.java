package ru.yandex.practicum.transfer.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.transfer.dto.AccountDto;

import java.math.BigDecimal;

@FeignClient(name = "accounts-service", url = "${accounts.service.url:http://accounts-service:8083}")
public interface AccountsClient {

    @PostMapping("/api/accounts/{login}/transfer/withdraw")
    AccountDto withdraw(@PathVariable("login") String login, @RequestBody BigDecimal amount);

    @PostMapping("/api/accounts/{login}/transfer/deposit")
    AccountDto deposit(@PathVariable("login") String login, @RequestBody BigDecimal amount);
}