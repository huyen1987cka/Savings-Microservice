package com.bank.lifecycle.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SettlementResponse {

    private String transactionNumber;

    private LocalDate executionDate;

    private String savingsAccount;

    private LocalDate settlementDate;

    private String paymentAccountNumber;

    private BigDecimal settlementAmount;

    private String settlementType;

    private String description;

    private String currency;

    private LocalDate accountingDate;

    private BigDecimal interestAmount;

    private BigDecimal updatedBalance;
}
