package com.bank.interestcalculation.repository;

import com.bank.interestcalculation.entity.SavingsContract;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavingsContractRepository extends JpaRepository<SavingsContract, String> {
}
