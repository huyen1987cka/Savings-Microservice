package com.bank.savingscontract.dto.request;

import com.bank.savingscontract.entity.InterestPaymentMethod;
import com.bank.savingscontract.entity.TermType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSavingsContractRequest {
    @NotBlank private String savingsAccount;
    @NotBlank private String currency;
    @NotNull @Positive private Integer term;
    @NotNull private TermType termType;
    @NotBlank private String productType;
    @NotNull @Positive private BigDecimal interestRate;
    @NotNull private InterestPaymentMethod interestPaymentMethod;
    @NotBlank private String acctId;
    private String customerId;
    @NotBlank private String acctCurr;
    @NotNull private LocalDate tranDate;
    @NotBlank private String tranId;
    @NotNull private LocalDate dueDate;
    @NotNull private LocalDate openDate;
    @NotNull @Positive private BigDecimal principalAmount;
}
