package com.bank.transaction.service.impl;

import com.bank.transaction.dto.request.CreateTransactionRequest;
import com.bank.transaction.dto.request.UpdateTransactionRequest;
import com.bank.transaction.dto.response.TransactionResponse;
import com.bank.transaction.entity.SavingTransaction;
import com.bank.transaction.entity.TenorType;
import com.bank.transaction.exception.DuplicateRequestException;
import com.bank.transaction.exception.TransactionNotFoundException;
import com.bank.transaction.repository.TransactionRepository;
import com.bank.transaction.service.TransactionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository repository;
    private final RestClient.Builder restClient;
    private final Random random = new Random();

    @Value("${services.account-service.base-url}")
    private String accountServiceBaseUrl;

    @Value("${services.savings-contract-service.base-url}")
    private String savingsContractServiceBaseUrl;

    public TransactionServiceImpl(TransactionRepository repository, RestClient.Builder restClient) {
        this.repository = repository;
        this.restClient = restClient;
    }

    @Override
    public TransactionResponse create(CreateTransactionRequest request) {
        if (repository.existsByRequestUuid(request.getRequestUuid())) {
            throw new DuplicateRequestException("requestUuid already exists");
        }

        // Step 1: Check balance and deduct FIRST (before saving transaction)
        deductFromPaymentAccount(request.getPaymentAccount(), request.getDepositAmount());

        // Step 2: Save transaction record
        LocalDate today = LocalDate.now();
        SavingTransaction transaction = SavingTransaction.builder()
                .id(UUID.randomUUID())
                .requestUuid(request.getRequestUuid())
                .customerId(request.getCustomerId())
                .acctId(generateUniqueNumeric(10, repository::existsByAcctId))
                .acctCurr(request.getCurrency())
                .tranDate(today)
                .tranId(generateUniqueNumeric(6, repository::existsByTranId))
                .dueDate(calculateDueDate(today, request.getTenorValue(), request.getTenorType()))
                .openDate(today)
                .paymentAccount(request.getPaymentAccount())
                .depositAmount(request.getDepositAmount())
                .tenorValue(request.getTenorValue())
                .tenorType(request.getTenorType())
                .productType(request.getProductType())
                .interestRate(request.getInterestRate())
                .interestPayoutMethod(request.getInterestPayoutMethod())
                .build();

        SavingTransaction saved = repository.save(transaction);

        // Step 3: Create savings contract in savingscontractservice
        try {
            createSavingsContract(saved);
        } catch (Exception e) {
            // Log but don't fail the transaction - contract creation is secondary
            System.err.println("Warning: Failed to create savings contract: " + e.getMessage());
        }

        return toResponse(saved);
    }

    private void deductFromPaymentAccount(String paymentAccountId, BigDecimal depositAmount) {
        try {
            // Get current account info
            Map accountResponse = restClient.build()
                    .get()
                    .uri(accountServiceBaseUrl + "/api/v1/accounts/" + paymentAccountId)
                    .retrieve()
                    .body(Map.class);

            if (accountResponse == null) {
                throw new IllegalStateException("Payment account not found: " + paymentAccountId);
            }

            BigDecimal currentBalance = new BigDecimal(accountResponse.get("balance").toString());
            if (currentBalance.compareTo(depositAmount) < 0) {
                throw new IllegalStateException("Insufficient balance in payment account. Current: " + currentBalance + ", Required: " + depositAmount);
            }

            // Deduct balance
            BigDecimal newBalance = currentBalance.subtract(depositAmount);
            Map<String, Object> updatePayload = new HashMap<>();
            updatePayload.put("accountName", accountResponse.get("accountName"));
            updatePayload.put("currency", accountResponse.get("currency"));
            updatePayload.put("balance", newBalance);
            updatePayload.put("status", accountResponse.get("status"));

            restClient.build()
                    .put()
                    .uri(accountServiceBaseUrl + "/api/v1/accounts/" + paymentAccountId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(updatePayload)
                    .retrieve()
                    .toBodilessEntity();

        } catch (IllegalStateException e) {
            throw e; // Re-throw business logic errors
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deduct from payment account: " + e.getMessage(), e);
        }
    }

    private void createSavingsContract(SavingTransaction saved) {
        Map<String, Object> contractPayload = new HashMap<>();
        contractPayload.put("savingsAccount", saved.getAcctId());
        contractPayload.put("currency", saved.getAcctCurr());
        contractPayload.put("term", saved.getTenorValue());
        contractPayload.put("termType", saved.getTenorType().name());
        contractPayload.put("productType", saved.getProductType());
        contractPayload.put("interestRate", saved.getInterestRate());
        contractPayload.put("interestPaymentMethod", saved.getInterestPayoutMethod());
        contractPayload.put("acctId", saved.getPaymentAccount());
        contractPayload.put("customerId", saved.getCustomerId());
        contractPayload.put("acctCurr", saved.getAcctCurr());
        contractPayload.put("tranDate", saved.getTranDate().toString());
        contractPayload.put("tranId", saved.getTranId());
        contractPayload.put("dueDate", saved.getDueDate().toString());
        contractPayload.put("openDate", saved.getOpenDate().toString());
        contractPayload.put("principalAmount", saved.getDepositAmount());

        restClient.build()
                .post()
                .uri(savingsContractServiceBaseUrl + "/api/v1/savings-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .body(contractPayload)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse findByTranIdAndDate(String tranId, LocalDate tranDate) {
        SavingTransaction transaction = repository.findByTranIdAndTranDate(tranId, tranDate)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));
        return toResponse(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public TransactionResponse updateByTranId(String tranId, UpdateTransactionRequest request) {
        SavingTransaction transaction = repository.findByTranId(tranId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));

        LocalDate today = LocalDate.now();
        transaction.setAcctCurr(request.getCurrency());
        transaction.setPaymentAccount(request.getPaymentAccount());
        transaction.setDepositAmount(request.getDepositAmount());
        transaction.setTenorValue(request.getTenorValue());
        transaction.setTenorType(request.getTenorType());
        transaction.setProductType(request.getProductType());
        transaction.setInterestRate(request.getInterestRate());
        transaction.setInterestPayoutMethod(request.getInterestPayoutMethod());
        transaction.setDueDate(calculateDueDate(today, request.getTenorValue(), request.getTenorType()));
        transaction.setOpenDate(today);
        transaction.setTranDate(today);
        transaction.setUpdatedAt(LocalDateTime.now());

        return toResponse(repository.save(transaction));
    }

    @Override
    @Transactional
    public void deleteByTranId(String tranId) {
        SavingTransaction transaction = repository.findByTranId(tranId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));
        repository.delete(transaction);
    }

    private TransactionResponse toResponse(SavingTransaction transaction) {
        return TransactionResponse.builder()
                .acctId(transaction.getAcctId())
                .acctCurr(transaction.getAcctCurr())
                .tranDate(transaction.getTranDate())
                .tranId(transaction.getTranId())
                .dueDate(transaction.getDueDate())
                .openDate(transaction.getOpenDate())
                .paymentAccount(transaction.getPaymentAccount())
                .depositAmount(transaction.getDepositAmount())
                .tenorValue(transaction.getTenorValue())
                .tenorType(transaction.getTenorType().name())
                .productType(transaction.getProductType())
                .interestRate(transaction.getInterestRate())
                .interestPayoutMethod(transaction.getInterestPayoutMethod())
                .build();
    }

    private LocalDate calculateDueDate(LocalDate fromDate, Integer tenorValue, TenorType tenorType) {
        return switch (tenorType) {
            case DAY -> fromDate.plusDays(tenorValue);
            case MONTH -> fromDate.plusMonths(tenorValue);
            case YEAR -> fromDate.plusYears(tenorValue);
        };
    }

    private String generateUniqueNumeric(int length, java.util.function.Predicate<String> existenceCheck) {
        String value;
        do {
            value = generateNumeric(length);
        } while (existenceCheck.test(value));
        return value;
    }

    private String generateNumeric(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int digit = (i == 0) ? random.nextInt(9) + 1 : random.nextInt(10);
            sb.append(digit);
        }
        return sb.toString();
    }
}
