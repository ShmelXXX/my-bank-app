package ru.yandex.practicum.accounts.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.accounts.dto.AccountDto;
import ru.yandex.practicum.accounts.exception.InsufficientFundsException;
import ru.yandex.practicum.accounts.model.Account;
import ru.yandex.practicum.accounts.repository.AccountRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Account Service Tests")
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private Account account;
    private AccountDto accountDto;

    @BeforeEach
    void setUp() {
        account = new Account();
        account.setId(1L);
        account.setLogin("ivanov");
        account.setName("Иван Иванов");
        account.setBirthDate(LocalDate.of(1990, 1, 15));
        account.setBalance(BigDecimal.valueOf(50000));

        accountDto = new AccountDto();
        accountDto.setId(1L);
        accountDto.setLogin("ivanov");
        accountDto.setName("Иван Иванов");
        accountDto.setBirthDate(LocalDate.of(1990, 1, 15));
        accountDto.setBalance(BigDecimal.valueOf(50000));
    }

    @Nested
    @DisplayName("Get Account Tests")
    class GetAccountTests {

        @Test
        @DisplayName("Should get account by login")
        void shouldGetAccountByLogin() {
            when(accountRepository.findByLogin("ivanov")).thenReturn(Optional.of(account));

            AccountDto result = accountService.getAccountByLogin("ivanov");

            assertThat(result).isNotNull();
            assertThat(result.getLogin()).isEqualTo("ivanov");
            assertThat(result.getName()).isEqualTo("Иван Иванов");
            assertThat(result.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(50000));
        }

        @Test
        @DisplayName("Should get all accounts")
        void shouldGetAllAccounts() {
            Account account2 = new Account();
            account2.setId(2L);
            account2.setLogin("petrov");
            account2.setName("Петр Петров");
            account2.setBirthDate(LocalDate.of(1985, 5, 20));
            account2.setBalance(BigDecimal.valueOf(75000));

            when(accountRepository.findAll()).thenReturn(List.of(account, account2));

            List<AccountDto> result = accountService.getAllAccounts();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getLogin()).isEqualTo("ivanov");
            assertThat(result.get(0).getBalance()).isEqualByComparingTo(BigDecimal.valueOf(50000));
            assertThat(result.get(1).getLogin()).isEqualTo("petrov");
            assertThat(result.get(1).getBalance()).isEqualByComparingTo(BigDecimal.valueOf(75000));
        }
    }

    @Nested
    @DisplayName("Update Account Tests")
    class UpdateAccountTests {

        @Test
        @DisplayName("Should update account name and birth date successfully")
        void shouldUpdateAccount() {
            AccountDto updateDto = new AccountDto();
            updateDto.setName("Иван Иванов Обновлен");
            updateDto.setBirthDate(LocalDate.of(1990, 1, 15));

            when(accountRepository.findByLogin("ivanov")).thenReturn(Optional.of(account));
            when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

            AccountDto result = accountService.updateAccount("ivanov", updateDto);

            assertThat(result.getName()).isEqualTo("Иван Иванов Обновлен");
            assertThat(result.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(50000));
            verify(accountRepository, times(1)).save(any(Account.class));
        }

    @Nested
    @DisplayName("Balance Operations Tests")
    class BalanceOperationsTests {

        @Test
        @DisplayName("Should deposit money successfully")
        void shouldDepositMoney() {
            BigDecimal depositAmount = BigDecimal.valueOf(1000);
            when(accountRepository.findByLogin("ivanov")).thenReturn(Optional.of(account));
            when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

            AccountDto result = accountService.deposit("ivanov", depositAmount);

            assertThat(result.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(51000));
            verify(accountRepository, times(1)).save(any(Account.class));
        }
    }

        @Test
        @DisplayName("Should withdraw money successfully")
        void shouldWithdrawMoney() {
            BigDecimal withdrawAmount = BigDecimal.valueOf(1000);
            when(accountRepository.findByLogin("ivanov")).thenReturn(Optional.of(account));
            when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

            AccountDto result = accountService.withdraw("ivanov", withdrawAmount);

            assertThat(result.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(49000));
        }

        @Test
        @DisplayName("Should throw exception when withdrawing more than balance")
        void shouldThrowExceptionWhenInsufficientFunds() {
            BigDecimal withdrawAmount = BigDecimal.valueOf(100000);
            when(accountRepository.findByLogin("ivanov")).thenReturn(Optional.of(account));

            assertThatThrownBy(() -> accountService.withdraw("ivanov", withdrawAmount))
                    .isInstanceOf(InsufficientFundsException.class)
                    .hasMessageContaining("Недостаточно средств");

            verify(accountRepository, never()).save(any(Account.class));
        }

    }
}