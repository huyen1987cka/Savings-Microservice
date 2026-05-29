package com.bank.savingscontract.repository;

import com.bank.savingscontract.entity.SavingsContract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavingsContractRepository extends JpaRepository<SavingsContract, String> {

    List<SavingsContract> findByAcctId(String acctId);
}
