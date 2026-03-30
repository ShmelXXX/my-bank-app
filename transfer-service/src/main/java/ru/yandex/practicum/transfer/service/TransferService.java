package ru.yandex.practicum.transfer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.transfer.client.AccountsClient;
import ru.yandex.practicum.transfer.client.NotificationsClient;
import ru.yandex.practicum.transfer.dto.AccountDto;
import ru.yandex.practicum.transfer.dto.NotificationRequest;
import ru.yandex.practicum.transfer.dto.TransferRequest;
import ru.yandex.practicum.transfer.dto.TransferResponse;
import ru.yandex.practicum.transfer.exception.InsufficientFundsException;
import ru.yandex.practicum.transfer.exception.TransferException;
import ru.yandex.practicum.transfer.model.Transfer;
import ru.yandex.practicum.transfer.repository.TransferRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final AccountsClient accountsClient;
    private final NotificationsClient notificationsClient;
    private final TransferRepository transferRepository;

    @Transactional
    public TransferResponse transfer(TransferRequest request, String username) {
        log.info("Processing transfer from {} to {}, amount: {}",
                request.getFromAccount(), request.getToAccount(), request.getAmount());

        // 1. Проверка, что пользователь переводит со своего счета
        if (!username.equals(request.getFromAccount())) {
            throw new TransferException("Вы можете переводить только со своего счета");
        }

        // 2. Проверка, что нельзя перевести самому себе
        if (request.getFromAccount().equals(request.getToAccount())) {
            throw new TransferException("Нельзя перевести деньги самому себе");
        }

        Transfer transfer = new Transfer();
        transfer.setFromAccount(request.getFromAccount());
        transfer.setToAccount(request.getToAccount());
        transfer.setAmount(request.getAmount());
        transfer.setDescription(request.getDescription());
        transfer.setCreatedAt(LocalDateTime.now());

        try {
            // 3. Снять деньги со счета отправителя
            AccountDto fromAccount = accountsClient.withdraw(request.getFromAccount(), request.getAmount());
            log.info("Withdrawn {} from {}", request.getAmount(), request.getFromAccount());

            // 4. Зачислить деньги на счет получателя
            AccountDto toAccount = accountsClient.deposit(request.getToAccount(), request.getAmount());
            log.info("Deposited {} to {}", request.getAmount(), request.getToAccount());

            // 5. Сохранить успешный перевод
            transfer.setStatus("SUCCESS");
            transfer.setBalanceAfterTransfer(fromAccount.getBalance());
            transferRepository.save(transfer);

            // 6. Отправить уведомление отправителю
            NotificationRequest fromNotification = new NotificationRequest();
            fromNotification.setType("TRANSFER_OUT");
            fromNotification.setAccountLogin(request.getFromAccount());
            fromNotification.setAmount(request.getAmount());
            fromNotification.setNewBalance(fromAccount.getBalance());
            fromNotification.setToAccount(request.getToAccount());
            fromNotification.setMessage(String.format("Перевод %.2f руб пользователю %s",
                    request.getAmount(), request.getToAccount()));
            fromNotification.setTimestamp(LocalDateTime.now());

            try {
                notificationsClient.sendNotification(fromNotification);
                log.debug("Notification sent to sender");
            } catch (Exception e) {
                log.error("Failed to send notification to sender: {}", e.getMessage());
            }

            // 7. Отправить уведомление получателю
            NotificationRequest toNotification = new NotificationRequest();
            toNotification.setType("TRANSFER_IN");
            toNotification.setAccountLogin(request.getToAccount());
            toNotification.setAmount(request.getAmount());
            toNotification.setNewBalance(toAccount.getBalance());
            toNotification.setToAccount(request.getFromAccount());
            toNotification.setMessage(String.format("Получен перевод %.2f руб от пользователя %s",
                    request.getAmount(), request.getFromAccount()));
            toNotification.setTimestamp(LocalDateTime.now());

            try {
                notificationsClient.sendNotification(toNotification);
                log.debug("Notification sent to receiver");
            } catch (Exception e) {
                log.error("Failed to send notification to receiver: {}", e.getMessage());
            }

            // 8. Формировать ответ
            TransferResponse response = new TransferResponse();
            response.setTransferId(transfer.getId());
            response.setFromAccount(request.getFromAccount());
            response.setToAccount(request.getToAccount());
            response.setAmount(request.getAmount());
            response.setDescription(request.getDescription());
            response.setStatus("SUCCESS");
            response.setMessage("Перевод выполнен успешно");
            response.setTimestamp(transfer.getCreatedAt());
            response.setNewBalance(fromAccount.getBalance());

            return response;

        } catch (InsufficientFundsException e) {
            transfer.setStatus("FAILED");
            transfer.setErrorMessage("Недостаточно средств");
            transferRepository.save(transfer);
            throw new InsufficientFundsException("Недостаточно средств на счете");
        } catch (Exception e) {
            transfer.setStatus("FAILED");
            transfer.setErrorMessage(e.getMessage());
            transferRepository.save(transfer);
            throw new TransferException("Ошибка при выполнении перевода: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> getTransferHistory(String login) {
        List<Transfer> transfers = transferRepository.findByFromAccountOrToAccountOrderByCreatedAtDesc(login, login);
        return transfers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TransferResponse getTransferById(Long id) {
        Transfer transfer = transferRepository.findById(id)
                .orElseThrow(() -> new TransferException("Перевод не найден"));
        return mapToResponse(transfer);
    }

    private TransferResponse mapToResponse(Transfer transfer) {
        TransferResponse response = new TransferResponse();
        response.setTransferId(transfer.getId());
        response.setFromAccount(transfer.getFromAccount());
        response.setToAccount(transfer.getToAccount());
        response.setAmount(transfer.getAmount());
        response.setDescription(transfer.getDescription());
        response.setStatus(transfer.getStatus());
        response.setMessage(transfer.getErrorMessage() != null ? transfer.getErrorMessage() : transfer.getStatus());
        response.setTimestamp(transfer.getCreatedAt());
        response.setNewBalance(transfer.getBalanceAfterTransfer());
        return response;
    }
}