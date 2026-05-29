package com.bank.savingscontract.dto.response;

import com.bank.savingscontract.entity.ContractStatus;
import com.bank.savingscontract.entity.InterestPaymentMethod;
import com.bank.savingscontract.entity.TermType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Getter
@Setter
public class SavingsContractResponse {

    private String savingsAccount;
    private String currency;
    private Integer term;
    private TermType termType;
    private String productType;
    private BigDecimal interestRate;
    private InterestPaymentMethod interestPaymentMethod;
    private String acctId;
    private String customerId;
    private String acctCurr;
    private LocalDate tranDate;
    private String tranId;
    private LocalDate dueDate;
    private LocalDate openDate;
    private BigDecimal principalAmount;
    private ContractStatus status;
}
