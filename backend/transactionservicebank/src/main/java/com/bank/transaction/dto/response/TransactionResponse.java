package com.bank.transaction.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Getter
@Setter
public class TransactionResponse {

    private String acctId;

    private String acctCurr;

    private LocalDate tranDate;

    private String tranId;

    private LocalDate dueDate;

    private LocalDate openDate;

    private String paymentAccount;

    private BigDecimal depositAmount;

    private Integer tenorValue;

    private String tenorType;

    private String productType;

    private BigDecimal interestRate;

    private String interestPayoutMethod;
}
