package ru.yandex.practicum.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.transfer.model.Transfer;
import java.util.List;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long> {
    List<Transfer> findByFromAccountOrderByCreatedAtDesc(String fromAccount);
    List<Transfer> findByToAccountOrderByCreatedAtDesc(String toAccount);
    List<Transfer> findByFromAccountOrToAccountOrderByCreatedAtDesc(String fromAccount, String toAccount);
}