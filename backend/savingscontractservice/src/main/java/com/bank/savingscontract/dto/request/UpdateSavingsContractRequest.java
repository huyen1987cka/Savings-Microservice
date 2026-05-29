package com.bank.savingscontract.dto.request;

import com.bank.savingscontract.entity.InterestPaymentMethod;
import com.bank.savingscontract.entity.TermType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateSavingsContractRequest {

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotNull(message = "Term is required")
    @Positive(message = "Term must be positive")
    private Integer term;

    @NotNull(message = "Term type is required")
    private TermType termType;

    @NotBlank(message = "Product type is required")
    private String productType;

    @NotNull(message = "Interest rate is required")
    @Positive(message = "Interest rate must be positive")
    private BigDecimal interestRate;

    @NotNull(message = "Interest payment method is required")
    private InterestPaymentMethod interestPaymentMethod;

    @NotBlank(message = "Account ID is required")
    private String acctId;

    @NotBlank(message = "Account currency is required")
    private String acctCurr;
}
