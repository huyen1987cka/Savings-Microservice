package com.bank.lifecycle.service.impl;

import com.bank.lifecycle.dto.request.CreateSettlementRequest;
import com.bank.lifecycle.dto.response.InterestCalculationResponse;
import com.bank.lifecycle.dto.response.SettlementResponse;
import com.bank.lifecycle.entity.SettlementTransaction;
import com.bank.lifecycle.exception.ExternalServiceException;
import com.bank.lifecycle.exception.SettlementNotFoundException;
import com.bank.lifecycle.mapper.SettlementMapper;
import com.bank.lifecycle.repository.SettlementTransactionRepository;
import com.bank.lifecycle.service.SettlementService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class SettlementServiceImpl implements SettlementService {

    private final SettlementTransactionRepository settlementTransactionRepository;
    private final RestTemplate restTemplate;
    private final String interestCalculationBaseUrl;
    private final String accountServiceBaseUrl;
    private final String savingsContractServiceBaseUrl;
    private final Random random = new Random();

    public SettlementServiceImpl(SettlementTransactionRepository settlementTransactionRepository,
                                 RestTemplate restTemplate,
                                 @Value("${services.interest-calculation.base-url}") String interestCalculationBaseUrl,
                                 @Value("${services.account-service.base-url}") String accountServiceBaseUrl,
                                 @Value("${services.savings-contract-service.base-url}") String savingsContractServiceBaseUrl) {
        this.settlementTransactionRepository = settlementTransactionRepository;
        this.restTemplate = restTemplate;
        this.interestCalculationBaseUrl = interestCalculationBaseUrl;
        this.accountServiceBaseUrl = accountServiceBaseUrl;
        this.savingsContractServiceBaseUrl = savingsContractServiceBaseUrl;
    }

    @Override
    public SettlementResponse createSettlement(CreateSettlementRequest request) {
        // Step 1: Call interestcalculationservice API to get interest amount
        BigDecimal interestAmount = callInterestCalculationService(request.getSavingsAccount(), request.getSettlementDate());

        // Step 2: Generate unique transaction number
        String transactionNumber = generateTransactionNumber();

        // Step 3: Calculate total amount to credit = settlementAmount + interestAmount
        BigDecimal totalCredit = request.getSettlementAmount().add(interestAmount);

        // Step 4: Credit payment account (add settlementAmount + interest to payment account balance)
        BigDecimal updatedBalance = creditPaymentAccount(request.getPaymentAccountNumber(), totalCredit);

        // Step 5: Close the savings contract (soft delete)
        closeSavingsContract(request.getSavingsAccount());

        // Step 6: Create entity using mapper
        SettlementTransaction entity = SettlementMapper.toEntity(request, transactionNumber, interestAmount);

        // Step 7: Persist settlement transaction
        settlementTransactionRepository.save(entity);

        // Step 8: Return response using mapper
        return SettlementMapper.toResponse(entity, updatedBalance);
    }

    @Override
    public List<SettlementResponse> findAll() {
        return settlementTransactionRepository.findAll().stream()
                .map(entity -> SettlementMapper.toResponse(entity, null))
                .toList();
    }

    @Override
    public SettlementResponse findByTransactionNumber(String transactionNumber) {
        SettlementTransaction entity = settlementTransactionRepository.findById(transactionNumber)
                .orElseThrow(() -> new SettlementNotFoundException(
                        "Settlement transaction not found with transaction number: " + transactionNumber));
        return SettlementMapper.toResponse(entity, null);
    }

    private BigDecimal callInterestCalculationService(String savingsAccount, java.time.LocalDate settlementDate) {
        try {
            String url = interestCalculationBaseUrl + "/api/v1/interest-calculations";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("savingsAccount", savingsAccount);
            requestBody.put("settlementDate", settlementDate.toString());

            InterestCalculationResponse response = restTemplate.postForObject(
                    url, requestBody, InterestCalculationResponse.class);

            if (response == null || response.getInterestAmount() == null) {
                throw new ExternalServiceException("Interest calculation service returned invalid response");
            }

            return response.getInterestAmount();
        } catch (RestClientException ex) {
            throw new ExternalServiceException("Interest calculation service unavailable");
        }
    }

    private String generateTransactionNumber() {
        StringBuilder sb = new StringBuilder("TXN");
        for (int i = 0; i < 17; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private BigDecimal creditPaymentAccount(String paymentAccountNumber, BigDecimal amount) {
        try {
            // Get current account info
            String getUrl = accountServiceBaseUrl + "/api/v1/accounts/" + paymentAccountNumber;
            Map<String, Object> accountResponse = restTemplate.getForObject(getUrl, Map.class);

            if (accountResponse == null) {
                throw new ExternalServiceException("Payment account not found: " + paymentAccountNumber);
            }

            BigDecimal currentBalance = new BigDecimal(accountResponse.get("balance").toString());
            BigDecimal newBalance = currentBalance.add(amount);

            // Update account with new balance
            Map<String, Object> updatePayload = new HashMap<>();
            updatePayload.put("accountName", accountResponse.get("accountName"));
            updatePayload.put("currency", accountResponse.get("currency"));
            updatePayload.put("balance", newBalance);
            updatePayload.put("status", accountResponse.get("status"));

            String putUrl = accountServiceBaseUrl + "/api/v1/accounts/" + paymentAccountNumber;
            restTemplate.put(putUrl, updatePayload);

            return newBalance;
        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to credit payment account: " + e.getMessage());
        }
    }

    private void closeSavingsContract(String savingsAccount) {
        try {
            String deleteUrl = savingsContractServiceBaseUrl + "/api/v1/savings-contracts/" + savingsAccount;
            restTemplate.delete(deleteUrl);
        } catch (Exception e) {
            // Log but don't fail - settlement is already processed
            System.err.println("Warning: Failed to close savings contract " + savingsAccount + ": " + e.getMessage());
        }
    }
}
