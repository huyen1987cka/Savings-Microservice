package com.bank.lifecycle.mapper;

import com.bank.lifecycle.dto.request.CreateSettlementRequest;
import com.bank.lifecycle.dto.response.SettlementResponse;
import com.bank.lifecycle.entity.SettlementTransaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SettlementMapper {

    public static SettlementResponse toResponse(SettlementTransaction entity, BigDecimal updatedBalance) {
        return SettlementResponse.builder()
                .transactionNumber(entity.getTransactionNumber())
                .executionDate(entity.getExecutionDate())
                .savingsAccount(entity.getSavingsAccount())
                .settlementDate(entity.getSettlementDate())
                .paymentAccountNumber(entity.getPaymentAccountNumber())
                .settlementAmount(entity.getSettlementAmount())
                .settlementType(entity.getSettlementType())
                .description(entity.getDescription())
                .currency(entity.getCurrency())
                .accountingDate(entity.getAccountingDate())
                .interestAmount(entity.getInterestAmount())
                .updatedBalance(updatedBalance)
                .build();
    }

    public static SettlementTransaction toEntity(CreateSettlementRequest request,
                                                  String transactionNumber,
                                                  BigDecimal interestAmount) {
        LocalDate today = LocalDate.now();
        return SettlementTransaction.builder()
                .transactionNumber(transactionNumber)
                .executionDate(today)
                .savingsAccount(request.getSavingsAccount())
                .settlementDate(request.getSettlementDate())
                .paymentAccountNumber(request.getPaymentAccountNumber())
                .settlementAmount(request.getSettlementAmount())
                .settlementType(request.getSettlementType())
                .description(request.getDescription())
                .currency(request.getCurrency())
                .accountingDate(today)
                .interestAmount(interestAmount)
                .build();
    }
}
