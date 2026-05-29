package com.bank.account.dto.response;

import com.bank.account.entity.AccountStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Getter
@Setter
public class AccountResponse {

    private String acctId;

    private String customerId;

    private String accountName;

    private BigDecimal balance;

    private String currency;

    private AccountStatus status;

    private LocalDate openDate;
}
