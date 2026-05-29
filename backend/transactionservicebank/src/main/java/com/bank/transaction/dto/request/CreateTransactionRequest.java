package com.bank.transaction.dto.request;

import com.bank.transaction.entity.TenorType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateTransactionRequest {

    @NotBlank
    private String requestUuid;

    @NotBlank
    private String customerId;

    @NotBlank
    private String paymentAccount;

    @NotBlank
    private String currency;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal depositAmount;

    @NotNull
    @Positive
    private Integer tenorValue;

    @NotNull
    private TenorType tenorType;

    @NotBlank
    private String productType;

    @NotNull
    @DecimalMin(value = "0.0001")
    private BigDecimal interestRate;

    @NotBlank
    private String interestPayoutMethod;
}
