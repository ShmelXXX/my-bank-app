package ru.yandex.practicum.cash.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.cash.client.AccountsClient;
import ru.yandex.practicum.cash.client.NotificationsClient;
import ru.yandex.practicum.cash.dto.AccountDto;
import ru.yandex.practicum.cash.dto.CashOperationRequest;
import ru.yandex.practicum.cash.dto.CashOperationResponse;
import ru.yandex.practicum.cash.dto.NotificationRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class CashService {

    private final AccountsClient accountsClient;
    private final NotificationsClient notificationsClient;

    public CashOperationResponse deposit(CashOperationRequest request) {
        log.info("Processing deposit: login={}, amount={}", request.getAccountLogin(), request.getAmount());

        try {
            // Вызываем Accounts Service для пополнения счета
            AccountDto updatedAccount = accountsClient.deposit(
                    request.getAccountLogin(),
                    request.getAmount()
            );

            // Создаем уведомление
            NotificationRequest notification = new NotificationRequest();
            notification.setType("deposit");
            notification.setAccountLogin(request.getAccountLogin());
            notification.setAmount(request.getAmount());
            notification.setNewBalance(updatedAccount.getBalance());
            notification.setMessage(String.format("Пополнение счета на %.2f руб. Новый баланс: %.2f руб.",
                    request.getAmount(), updatedAccount.getBalance()));

            // Отправляем уведомление (асинхронно, не блокируем ответ)
            try {
                notificationsClient.sendNotification(notification);
            } catch (Exception e) {
                log.error("Failed to send notification: {}", e.getMessage());
            }

            // Формируем ответ
            CashOperationResponse response = new CashOperationResponse();
            response.setStatus("SUCCESS");
            response.setMessage("Счет успешно пополнен");
            response.setNewBalance(updatedAccount.getBalance());
            response.setAccountLogin(request.getAccountLogin());

            return response;

        } catch (Exception e) {
            log.error("Error processing deposit: {}", e.getMessage());
            throw new RuntimeException("Ошибка при пополнении счета: " + e.getMessage());
        }
    }

    public CashOperationResponse withdraw(CashOperationRequest request) {
        log.info("Processing withdraw: login={}, amount={}", request.getAccountLogin(), request.getAmount());

        try {
            // Вызываем Accounts Service для снятия со счета
            AccountDto updatedAccount = accountsClient.withdraw(
                    request.getAccountLogin(),
                    request.getAmount()
            );

            // Создаем уведомление
            NotificationRequest notification = new NotificationRequest();
            notification.setType("withdraw");
            notification.setAccountLogin(request.getAccountLogin());
            notification.setAmount(request.getAmount());
            notification.setNewBalance(updatedAccount.getBalance());
            notification.setMessage(String.format("Снятие со счета %.2f руб. Новый баланс: %.2f руб.",
                    request.getAmount(), updatedAccount.getBalance()));

            // Отправляем уведомление (асинхронно, не блокируем ответ)
            try {
                notificationsClient.sendNotification(notification);
            } catch (Exception e) {
                log.error("Failed to send notification: {}", e.getMessage());
            }

            // Формируем ответ
            CashOperationResponse response = new CashOperationResponse();
            response.setStatus("SUCCESS");
            response.setMessage("Средства успешно сняты");
            response.setNewBalance(updatedAccount.getBalance());
            response.setAccountLogin(request.getAccountLogin());

            return response;

        } catch (Exception e) {
            log.error("Error processing withdraw: {}", e.getMessage());
            throw new RuntimeException("Ошибка при снятии средств: " + e.getMessage());
        }
    }
}
