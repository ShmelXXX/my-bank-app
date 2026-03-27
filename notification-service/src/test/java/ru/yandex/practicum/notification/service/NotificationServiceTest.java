package ru.yandex.practicum.notification.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.notification.dto.NotificationRequest;
import ru.yandex.practicum.notification.model.Notification;
import ru.yandex.practicum.notification.repository.NotificationRepository;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Notification Service Tests")
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private NotificationRequest depositRequest;
    private NotificationRequest withdrawRequest;
    private NotificationRequest transferOutRequest;
    private NotificationRequest transferInRequest;

    @BeforeEach
    void setUp() {
        // DEPOSIT запрос
        depositRequest = new NotificationRequest();
        depositRequest.setType("DEPOSIT");
        depositRequest.setAccountLogin("ivanov");
        depositRequest.setAmount(BigDecimal.valueOf(1000));
        depositRequest.setNewBalance(BigDecimal.valueOf(51000));
        depositRequest.setMessage("Пополнение счета на 1000 руб");

        // WITHDRAW запрос
        withdrawRequest = new NotificationRequest();
        withdrawRequest.setType("WITHDRAW");
        withdrawRequest.setAccountLogin("ivanov");
        withdrawRequest.setAmount(BigDecimal.valueOf(500));
        withdrawRequest.setNewBalance(BigDecimal.valueOf(50500));
        withdrawRequest.setMessage("Снятие со счета 500 руб");

        // TRANSFER_OUT запрос (отправитель)
        transferOutRequest = new NotificationRequest();
        transferOutRequest.setType("TRANSFER_OUT");
        transferOutRequest.setAccountLogin("ivanov");
        transferOutRequest.setAmount(BigDecimal.valueOf(1000));
        transferOutRequest.setNewBalance(BigDecimal.valueOf(49000));
        transferOutRequest.setToAccount("petrov");
        transferOutRequest.setMessage("Перевод 1000 руб пользователю petrov");

        // TRANSFER_IN запрос (получатель)
        transferInRequest = new NotificationRequest();
        transferInRequest.setType("TRANSFER_IN");
        transferInRequest.setAccountLogin("petrov");
        transferInRequest.setAmount(BigDecimal.valueOf(1000));
        transferInRequest.setNewBalance(BigDecimal.valueOf(76000));
        transferInRequest.setToAccount("ivanov");
        transferInRequest.setMessage("Получен перевод 1000 руб от пользователя ivanov");
    }

    @Nested
    @DisplayName("Save Notification Tests")
    class SaveNotificationTests {

        @Test
        @DisplayName("Should save DEPOSIT notification")
        void shouldSaveDepositNotification() {
            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

            notificationService.sendNotification(depositRequest);

            verify(notificationRepository, times(1)).save(captor.capture());
            Notification saved = captor.getValue();

            assertThat(saved).isNotNull();
            assertThat(saved.getType()).isEqualTo("DEPOSIT");
            assertThat(saved.getAccountLogin()).isEqualTo("ivanov");
            assertThat(saved.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(1000));
            assertThat(saved.getBalanceAfter()).isEqualByComparingTo(BigDecimal.valueOf(51000));
            assertThat(saved.getMessage()).isEqualTo("Пополнение счета на 1000 руб");
            assertThat(saved.isSent()).isTrue();
            assertThat(saved.getCreatedAt()).isNotNull();
        }

        @Test
        @DisplayName("Should save WITHDRAW notification")
        void shouldSaveWithdrawNotification() {
            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

            notificationService.sendNotification(withdrawRequest);

            verify(notificationRepository, times(1)).save(captor.capture());
            Notification saved = captor.getValue();

            assertThat(saved.getType()).isEqualTo("WITHDRAW");
            assertThat(saved.getAccountLogin()).isEqualTo("ivanov");
            assertThat(saved.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(500));
            assertThat(saved.getBalanceAfter()).isEqualByComparingTo(BigDecimal.valueOf(50500));
        }

        @Test
        @DisplayName("Should save TRANSFER_OUT notification")
        void shouldSaveTransferOutNotification() {
            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

            notificationService.sendNotification(transferOutRequest);

            verify(notificationRepository, times(1)).save(captor.capture());
            Notification saved = captor.getValue();

            assertThat(saved.getType()).isEqualTo("TRANSFER_OUT");
            assertThat(saved.getAccountLogin()).isEqualTo("ivanov");
            assertThat(saved.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(1000));
            assertThat(saved.getBalanceAfter()).isEqualByComparingTo(BigDecimal.valueOf(49000));
            assertThat(saved.getToAccount()).isEqualTo("petrov");
        }

        @Test
        @DisplayName("Should save TRANSFER_IN notification")
        void shouldSaveTransferInNotification() {
            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

            notificationService.sendNotification(transferInRequest);

            verify(notificationRepository, times(1)).save(captor.capture());
            Notification saved = captor.getValue();

            assertThat(saved.getType()).isEqualTo("TRANSFER_IN");
            assertThat(saved.getAccountLogin()).isEqualTo("petrov");
            assertThat(saved.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(1000));
            assertThat(saved.getBalanceAfter()).isEqualByComparingTo(BigDecimal.valueOf(76000));
            assertThat(saved.getToAccount()).isEqualTo("ivanov");
        }
    }
}