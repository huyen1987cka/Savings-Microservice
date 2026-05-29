package com.bank.account.dto.request;

import com.bank.account.entity.AccountStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateAccountRequest {

    @NotBlank
    private String customerId;

    @NotBlank
    private String accountName;

    @NotBlank
    private String currency;

    @NotNull
    private BigDecimal balance;

    @NotNull
    private AccountStatus status;
}

