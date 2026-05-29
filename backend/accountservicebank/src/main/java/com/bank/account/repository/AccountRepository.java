package com.bank.account.repository;

import com.bank.account.entity.PaymentAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository
        extends JpaRepository<PaymentAccount, String> {

    List<PaymentAccount> findByCustomerIdIgnoreCase(String customerId);
}
