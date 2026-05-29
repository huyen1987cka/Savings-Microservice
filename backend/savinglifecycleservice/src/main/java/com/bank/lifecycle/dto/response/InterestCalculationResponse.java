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
public class InterestCalculationResponse {

    private String savingsAccount;

    private BigDecimal principalAmount;

    private BigDecimal annualInterestRate;

    private LocalDate openDate;

    private LocalDate settlementDate;

    private Integer depositMonths;

    private BigDecimal interestAmount;
}
