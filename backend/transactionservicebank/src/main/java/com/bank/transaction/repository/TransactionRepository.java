package com.bank.transaction.repository;

import com.bank.transaction.entity.SavingTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<SavingTransaction, UUID> {

    Optional<SavingTransaction> findByTranId(String tranId);

    Optional<SavingTransaction> findByTranIdAndTranDate(String tranId, LocalDate tranDate);

    boolean existsByTranId(String tranId);

    boolean existsByAcctId(String acctId);

    boolean existsByRequestUuid(String requestUuid);
}
