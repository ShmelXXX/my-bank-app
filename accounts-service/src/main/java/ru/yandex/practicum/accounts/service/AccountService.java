package ru.yandex.practicum.accounts.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.accounts.dto.AccountDto;
import ru.yandex.practicum.accounts.exception.InsufficientFundsException;
import ru.yandex.practicum.accounts.model.Account;
import ru.yandex.practicum.accounts.repository.AccountRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public AccountDto createAccount(AccountDto accountDto) {
        if (accountRepository.existsByLogin(accountDto.getLogin())) {
            throw new RuntimeException("Account with login " + accountDto.getLogin() + " already exists");
        }

        Account account = new Account();
        account.setLogin(accountDto.getLogin());
        account.setName(accountDto.getName());
        account.setBirthDate(accountDto.getBirthDate());
        account.setBalance(accountDto.getBalance() != null ? accountDto.getBalance() : BigDecimal.ZERO);

        Account savedAccount = accountRepository.save(account);
        return mapToDto(savedAccount);
    }

    @Transactional(readOnly = true)
    public List<AccountDto> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountDto getAccountByLogin(String login) {
        Account account = accountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Account not found with login: " + login));
        return mapToDto(account);
    }

    @Transactional
    public AccountDto updateAccount(String login, AccountDto accountDto) {
        Account account = accountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Account not found with login: " + login));

        account.setName(accountDto.getName());
        account.setBirthDate(accountDto.getBirthDate());

        Account updatedAccount = accountRepository.save(account);
        return mapToDto(updatedAccount);
    }

    @Transactional
    public AccountDto deposit(String login, BigDecimal amount) {
        Account account = accountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Account not found with login: " + login));

        account.setBalance(account.getBalance().add(amount));
        Account updatedAccount = accountRepository.save(account);
        return mapToDto(updatedAccount);
    }

    @Transactional
    public AccountDto withdraw(String login, BigDecimal amount) {
        Account account = accountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Account not found with login: " + login));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Недостаточно средств на счете");
        }

        account.setBalance(account.getBalance().subtract(amount));
        Account updatedAccount = accountRepository.save(account);
        return mapToDto(updatedAccount);
    }

    private AccountDto mapToDto(Account account) {
        AccountDto dto = new AccountDto();
        dto.setId(account.getId());
        dto.setLogin(account.getLogin());
        dto.setName(account.getName());
        dto.setBirthDate(account.getBirthDate());
        dto.setBalance(account.getBalance());
        return dto;
    }
}