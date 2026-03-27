package ru.yandex.practicum.transfer.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.transfer.client.AccountsClient;
import ru.yandex.practicum.transfer.client.NotificationsClient;
import ru.yandex.practicum.transfer.dto.AccountDto;
import ru.yandex.practicum.transfer.dto.TransferRequest;
import ru.yandex.practicum.transfer.dto.TransferResponse;
import ru.yandex.practicum.transfer.exception.InsufficientFundsException;
import ru.yandex.practicum.transfer.exception.TransferException;
import ru.yandex.practicum.transfer.repository.TransferRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Transfer Service Tests")
class TransferServiceTest {

    @Mock
    private AccountsClient accountsClient;

    @Mock
    private NotificationsClient notificationsClient;

    @Mock
    private TransferRepository transferRepository;

    @InjectMocks
    private TransferService transferService;

    private TransferRequest request;
    private AccountDto fromAccount;
    private AccountDto toAccount;

    @BeforeEach
    void setUp() {
        request = new TransferRequest();
        request.setFromAccount("ivanov");
        request.setToAccount("petrov");
        request.setAmount(BigDecimal.valueOf(1000));
        request.setDescription("Тестовый перевод");

        fromAccount = new AccountDto();
        fromAccount.setId(1L);
        fromAccount.setLogin("ivanov");
        fromAccount.setName("Иван Иванов");
        fromAccount.setBirthDate(LocalDate.of(1990, 1, 15));
        fromAccount.setBalance(BigDecimal.valueOf(50000));

        toAccount = new AccountDto();
        toAccount.setId(2L);
        toAccount.setLogin("petrov");
        toAccount.setName("Петр Петров");
        toAccount.setBirthDate(LocalDate.of(1985, 5, 20));
        toAccount.setBalance(BigDecimal.valueOf(75000));
    }

    @Nested
    @DisplayName("Transfer Validation Tests")
    class TransferValidationTests {

        @Test
        @DisplayName("Should throw exception when transferring from another account")
        void shouldThrowExceptionWhenTransferringFromAnotherAccount() {
            assertThatThrownBy(() -> transferService.transfer(request, "petrov"))
                    .isInstanceOf(TransferException.class)
                    .hasMessageContaining("только со своего счета");

            verify(accountsClient, never()).withdraw(any(), any());
            verify(accountsClient, never()).deposit(any(), any());
            verify(notificationsClient, never()).sendNotification(any());
        }
    }

    @Nested
    @DisplayName("Transfer Execution Tests")
    class TransferExecutionTests {
        @Test
        @DisplayName("Should transfer money successfully")
        void shouldTransferMoneySuccessfully() {
            AccountDto fromAfterWithdraw = new AccountDto();
            fromAfterWithdraw.setBalance(BigDecimal.valueOf(49000));

            AccountDto toAfterDeposit = new AccountDto();
            toAfterDeposit.setBalance(BigDecimal.valueOf(76000));

            when(accountsClient.withdraw("ivanov", BigDecimal.valueOf(1000)))
                    .thenReturn(fromAfterWithdraw);
            when(accountsClient.deposit("petrov", BigDecimal.valueOf(1000)))
                    .thenReturn(toAfterDeposit);
            when(transferRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            TransferResponse response = transferService.transfer(request, "ivanov");

            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("SUCCESS");
            assertThat(response.getFromAccount()).isEqualTo("ivanov");
            assertThat(response.getToAccount()).isEqualTo("petrov");
            assertThat(response.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(1000));
            assertThat(response.getNewBalance()).isEqualByComparingTo(BigDecimal.valueOf(49000));

            verify(accountsClient, times(1)).withdraw("ivanov", BigDecimal.valueOf(1000));
            verify(accountsClient, times(1)).deposit("petrov", BigDecimal.valueOf(1000));
            verify(notificationsClient, times(2)).sendNotification(any());
            verify(transferRepository, times(1)).save(any());
        }

    }

    @Nested
    @DisplayName("Insufficient Funds Tests")
    class InsufficientFundsTests {
        @Test
        @DisplayName("Should throw exception when insufficient funds")
        void shouldThrowExceptionWhenInsufficientFunds() {
            when(accountsClient.withdraw("ivanov", BigDecimal.valueOf(1000)))
                    .thenThrow(new InsufficientFundsException("Недостаточно средств"));

            assertThatThrownBy(() -> transferService.transfer(request, "ivanov"))
                    .isInstanceOf(InsufficientFundsException.class)
                    .hasMessageContaining("Недостаточно средств");

            verify(accountsClient, times(1)).withdraw("ivanov", BigDecimal.valueOf(1000));
            verify(accountsClient, never()).deposit(any(), any());
            verify(transferRepository, times(1)).save(any());
        }
    }
}