package com.bank.savingscontract.mapper;

import com.bank.savingscontract.dto.response.SavingsContractResponse;
import com.bank.savingscontract.entity.SavingsContract;

public class SavingsContractMapper {

    public static SavingsContractResponse toResponse(SavingsContract contract) {
        return SavingsContractResponse.builder()
                .savingsAccount(contract.getSavingsAccount())
                .currency(contract.getCurrency())
                .term(contract.getTerm())
                .termType(contract.getTermType())
                .productType(contract.getProductType())
                .interestRate(contract.getInterestRate())
                .interestPaymentMethod(contract.getInterestPaymentMethod())
                .acctId(contract.getAcctId())
                .customerId(contract.getCustomerId())
                .acctCurr(contract.getAcctCurr())
                .tranDate(contract.getTranDate())
                .tranId(contract.getTranId())
                .dueDate(contract.getDueDate())
                .openDate(contract.getOpenDate())
                .principalAmount(contract.getPrincipalAmount())
                .status(contract.getStatus())
                .build();
    }
}
