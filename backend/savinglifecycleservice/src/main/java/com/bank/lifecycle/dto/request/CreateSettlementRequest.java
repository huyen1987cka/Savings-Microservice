package com.bank.lifecycle.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
public class CreateSettlementRequest {

    @NotBlank(message = "Savings account is required")
    private String savingsAccount;

    @NotNull(message = "Settlement date is required")
    private LocalDate settlementDate;

    @NotBlank(message = "Payment account number is required")
    private String paymentAccountNumber;

    @NotNull(message = "Settlement amount is required")
    @Positive(message = "Settlement amount must be greater than 0")
    private BigDecimal settlementAmount;

    @NotBlank(message = "Settlement type is required")
    private String settlementType;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @NotBlank(message = "Currency is required")
    private String currency;
}
