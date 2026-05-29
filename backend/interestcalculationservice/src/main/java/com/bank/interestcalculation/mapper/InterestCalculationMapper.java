package com.bank.interestcalculation.mapper;

import com.bank.interestcalculation.dto.response.InterestCalculationResponse;
import com.bank.interestcalculation.entity.SavingsContract;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InterestCalculationMapper {

    public static InterestCalculationResponse toResponse(
            SavingsContract contract,
            LocalDate settlementDate,
            int depositMonths,
            BigDecimal interestAmount,
            boolean earlySettlement,
            long depositDays) {

        return InterestCalculationResponse.builder()
                .savingsAccount(contract.getSavingsAccount())
                .principalAmount(contract.getPrincipalAmount())
                .annualInterestRate(contract.getInterestRate())
                .openDate(contract.getOpenDate())
                .settlementDate(settlementDate)
                .depositMonths(depositMonths)
                .interestAmount(interestAmount)
                .earlySettlement(earlySettlement)
                .depositDays(depositDays)
                .build();
    }
}
