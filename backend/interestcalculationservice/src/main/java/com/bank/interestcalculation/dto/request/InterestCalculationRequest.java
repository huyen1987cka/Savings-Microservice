package com.bank.interestcalculation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterestCalculationRequest {

    @NotBlank(message = "Savings account is required")
    private String savingsAccount;

    @NotNull(message = "Settlement date is required")
    private LocalDate settlementDate;
}
