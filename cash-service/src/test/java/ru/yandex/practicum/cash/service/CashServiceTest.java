package ru.yandex.practicum.cash.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.cash.client.AccountsClient;
import ru.yandex.practicum.cash.client.NotificationsClient;
import ru.yandex.practicum.cash.dto.AccountDto;
import ru.yandex.practicum.cash.dto.CashOperationRequest;
import ru.yandex.practicum.cash.dto.CashOperationResponse;
import ru.yandex.practicum.cash.dto.NotificationRequest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Cash Service Tests")
class CashServiceTest {

    @Mock
    private AccountsClient accountsClient;

    @Mock
    private NotificationsClient notificationsClient;

    @InjectMocks
    private CashService cashService;

    private CashOperationRequest request;
    private AccountDto account;

    @BeforeEach
    void setUp() {
        request = new CashOperationRequest();
        request.setAccountLogin("ivanov");
        request.setAmount(BigDecimal.valueOf(1000));

        account = new AccountDto();
        account.setId(1L);
        account.setLogin("ivanov");
        account.setName("Иван Иванов");
        account.setBirthDate(LocalDate.of(1990, 1, 15));
        account.setBalance(BigDecimal.valueOf(50000));
    }

    @Nested
    @DisplayName("Deposit Tests")
    class DepositTests {
        @Test
        @DisplayName("Should deposit money successfully")
        void shouldDepositMoney() {
            AccountDto updatedAccount = new AccountDto();
            updatedAccount.setId(1L);
            updatedAccount.setLogin("ivanov");
            updatedAccount.setName("Иван Иванов");
            updatedAccount.setBalance(BigDecimal.valueOf(51000));

            when(accountsClient.deposit("ivanov", BigDecimal.valueOf(1000)))
                    .thenReturn(updatedAccount);

            CashOperationResponse response = cashService.deposit(request);

            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("SUCCESS");
            assertThat(response.getNewBalance()).isEqualByComparingTo(BigDecimal.valueOf(51000));
            assertThat(response.getAccountLogin()).isEqualTo("ivanov");

            verify(accountsClient, times(1)).deposit("ivanov", BigDecimal.valueOf(1000));
            verify(notificationsClient, times(1)).sendNotification(any(NotificationRequest.class));
        }
    }

    @Nested
    @DisplayName("Withdraw Tests")
    class WithdrawTests {
        @Test
        @DisplayName("Should withdraw money successfully")
        void shouldWithdrawMoney() {
            AccountDto updatedAccount = new AccountDto();
            updatedAccount.setId(1L);
            updatedAccount.setLogin("ivanov");
            updatedAccount.setBalance(BigDecimal.valueOf(49000));

            when(accountsClient.withdraw("ivanov", BigDecimal.valueOf(1000)))
                    .thenReturn(updatedAccount);

            CashOperationResponse response = cashService.withdraw(request);

            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("SUCCESS");
            assertThat(response.getNewBalance()).isEqualByComparingTo(BigDecimal.valueOf(49000));

            verify(accountsClient, times(1)).withdraw("ivanov", BigDecimal.valueOf(1000));
            verify(notificationsClient, times(1)).sendNotification(any(NotificationRequest.class));
        }
    }
}