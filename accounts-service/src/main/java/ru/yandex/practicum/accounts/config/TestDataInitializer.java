package ru.yandex.practicum.accounts.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.accounts.dto.AccountDto;
import ru.yandex.practicum.accounts.service.AccountService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TestDataInitializer implements CommandLineRunner {

    private final AccountService accountService;

    @Override
    public void run(String... args) {
        log.info("=== Проверка тестовых пользователей ===");

        List<TestUser> testUsers = List.of(
                new TestUser("ivanov", "Иван Иванов", LocalDate.of(1990, 1, 15), new BigDecimal("50000.00")),
                new TestUser("petrov", "Петр Петров", LocalDate.of(1985, 5, 20), new BigDecimal("75000.00")),
                new TestUser("sidorova", "Анна Сидорова", LocalDate.of(1992, 3, 25), new BigDecimal("100000.00"))
        );

        for (TestUser testUser : testUsers) {
            try {
                // Проверяем, существует ли пользователь
                accountService.getAccountByLogin(testUser.login);
                log.info("Пользователь {} уже существует, пропускаем", testUser.login);
            } catch (RuntimeException e) {
                // Пользователь не найден, создаем нового
                AccountDto newAccount = new AccountDto();
                newAccount.setLogin(testUser.login);
                newAccount.setName(testUser.name);
                newAccount.setBirthDate(testUser.birthDate);
                newAccount.setBalance(testUser.balance);

                accountService.createAccount(newAccount);
                log.info("✅ Создан тестовый пользователь: {} ({}), баланс: {} руб",
                        testUser.login, testUser.name, testUser.balance);
            }
        }

        log.info("=== Текущие пользователи в системе ===");
        accountService.getAllAccounts().forEach(account ->
                log.info("  - {} ({}): {} руб",
                        account.getLogin(), account.getName(), account.getBalance())
        );
    }

    @lombok.AllArgsConstructor
    private static class TestUser {
        private final String login;
        private final String name;
        private final LocalDate birthDate;
        private final BigDecimal balance;
    }
}