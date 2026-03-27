package ru.yandex.practicum.mybankfront.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.mybankfront.controller.dto.AccountDto;
import ru.yandex.practicum.mybankfront.controller.dto.CashAction;
import ru.yandex.practicum.mybankfront.controller.dto.CashOperationDto;
import ru.yandex.practicum.mybankfront.service.AccountsService;
import ru.yandex.practicum.mybankfront.service.CashService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Controller
public class MainController {

    private final AccountsService accountsService;
    private final CashService cashService;

    public MainController(AccountsService accountsService, CashService cashService) {
        this.accountsService = accountsService;
        this.cashService = cashService;
    }

    @GetMapping
    public String index() {
        return "redirect:/account";
    }

    @GetMapping("/account")
    public String getAccount(Model model, @AuthenticationPrincipal OidcUser user) {
        try {
            String login = user.getPreferredUsername();
            AccountDto account = accountsService.getCurrentUserAccount(login);
            List<AccountDto> otherAccounts = accountsService.getAllOtherAccounts(login);

            model.addAttribute("name", account.getName());
            model.addAttribute("birthdate", account.getBirthDate().toString());
            model.addAttribute("sum", account.getBalance());
            model.addAttribute("accounts", otherAccounts);
            model.addAttribute("errors", null);
            model.addAttribute("info", null);
        } catch (Exception e) {
            model.addAttribute("errors", List.of("Ошибка загрузки данных: " + e.getMessage()));
        }

        return "main";
    }

    @PostMapping("/account")
    public String editAccount(
            Model model,
            @RequestParam("name") String name,
            @RequestParam("birthdate") LocalDate birthdate,
            @AuthenticationPrincipal OidcUser user
    ) {
        try {
            String login = user.getPreferredUsername();

            // Валидация возраста (18+)
            if (Period.between(birthdate, LocalDate.now()).getYears() < 18) {
                model.addAttribute("errors", List.of("Возраст должен быть старше 18 лет"));
                return getAccount(model, user);
            }

            AccountDto updatedAccount = accountsService.updateAccount(login, name, birthdate);

            model.addAttribute("name", updatedAccount.getName());
            model.addAttribute("birthdate", updatedAccount.getBirthDate().toString());
            model.addAttribute("sum", updatedAccount.getBalance());
            model.addAttribute("accounts", accountsService.getAllOtherAccounts(login));
            model.addAttribute("info", "Данные успешно обновлены");
        } catch (Exception e) {
            model.addAttribute("errors", List.of("Ошибка обновления: " + e.getMessage()));
        }

        return "main";
    }

    @PostMapping("/cash")
    public String editCash(
            Model model,
            @RequestParam("value") int value,
            @RequestParam("action") CashAction action,
            @AuthenticationPrincipal OidcUser user
    ) {
        try {
            String login = user.getPreferredUsername();
            CashOperationDto result;

            if (action == CashAction.PUT) {
                result = cashService.deposit(login, BigDecimal.valueOf(value));
            } else {
                result = cashService.withdraw(login, BigDecimal.valueOf(value));
            }

            AccountDto account = accountsService.getCurrentUserAccount(login);
            List<AccountDto> otherAccounts = accountsService.getAllOtherAccounts(login);

            model.addAttribute("name", account.getName());
            model.addAttribute("birthdate", account.getBirthDate().toString());
            model.addAttribute("sum", result.getNewBalance());
            model.addAttribute("accounts", otherAccounts);
            model.addAttribute("info", action == CashAction.PUT ?
                    "Положено " + value + " руб" : "Снято " + value + " руб");
        } catch (RuntimeException e) {
            model.addAttribute("errors", List.of(e.getMessage()));
        }

        return "main";
    }

    @PostMapping("/transfer")
    public String transfer(
            Model model,
            @RequestParam("value") int value,
            @RequestParam("login") String login,
            @AuthenticationPrincipal OidcUser user
    ) {
        // TODO: Реализовать после создания Transfer Service
        model.addAttribute("errors", List.of("Функция перевода пока не реализована"));
        return getAccount(model, user);
    }
}