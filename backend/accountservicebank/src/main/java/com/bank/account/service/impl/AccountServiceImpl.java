package com.bank.account.service.impl;

import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.request.UpdateAccountRequest;
import com.bank.account.dto.response.AccountResponse;
import com.bank.account.entity.AccountStatus;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.mapper.AccountMapper;
import com.bank.account.repository.AccountRepository;
import com.bank.account.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.bank.account.entity.PaymentAccount;

import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl
        implements AccountService {

    private final AccountRepository repository;
    private static final SecureRandom RNG = new SecureRandom();

    @Override
    public AccountResponse create(CreateAccountRequest request) {
        PaymentAccount account = PaymentAccount.builder()
                .acctId(generateUniqueAcctId())
                .customerId(request.getCustomerId())
                .accountName(request.getAccountName())
                .currency(request.getCurrency())
                .balance(request.getBalance())
                .status(request.getStatus() == null ? AccountStatus.ACTIVE : request.getStatus())
                .build();

        return AccountMapper.toResponse(repository.save(account));
    }

    @Override
    public List<AccountResponse> findAll() {

        return repository.findAll()
                .stream()
                .map(AccountMapper::toResponse)
                .toList();
    }

    @Override
    public List<AccountResponse> findByCustomerId(String customerId) {
        return repository.findByCustomerIdIgnoreCase(customerId.trim())
                .stream()
                .map(AccountMapper::toResponse)
                .toList();
    }

    @Override
    public AccountResponse findByAcctId(String acctId) {
        PaymentAccount account = repository.findById(acctId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        return AccountMapper.toResponse(account);
    }

    @Override
    public AccountResponse update(String acctId, UpdateAccountRequest request) {
        PaymentAccount account = repository.findById(acctId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));

        account.setAccountName(request.getAccountName());
        account.setCurrency(request.getCurrency());
        account.setBalance(request.getBalance());
        account.setStatus(request.getStatus());

        return AccountMapper.toResponse(repository.save(account));
    }

    @Override
    public void delete(String acctId) {
        if (!repository.existsById(acctId)) {
            throw new AccountNotFoundException("Account not found");
        }
        repository.deleteById(acctId);
    }

    private String generateUniqueAcctId() {
        // 10-digit numeric account id
        for (int i = 0; i < 20; i++) {
            String candidate = random10Digits();
            if (!repository.existsById(candidate)) {
                return candidate;
            }
        }
        // extremely unlikely, but guarantees uniqueness
        throw new IllegalStateException("Failed to generate unique AcctId");
    }

    private static String random10Digits() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(RNG.nextInt(10));
        }
        // avoid leading 0 if you want strictly 10-digit number representation
        if (sb.charAt(0) == '0') {
            sb.setCharAt(0, (char) ('1' + RNG.nextInt(9)));
        }
        return sb.toString();
    }
}
