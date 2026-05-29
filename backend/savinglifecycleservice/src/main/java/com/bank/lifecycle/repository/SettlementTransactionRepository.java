package com.bank.lifecycle.repository;

import com.bank.lifecycle.entity.SettlementTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementTransactionRepository extends JpaRepository<SettlementTransaction, String> {
}
