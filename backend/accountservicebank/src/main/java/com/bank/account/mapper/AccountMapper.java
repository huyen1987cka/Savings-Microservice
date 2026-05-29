package com.bank.account.mapper;

import com.bank.account.dto.response.AccountResponse;
import com.bank.account.entity.PaymentAccount;

public class AccountMapper {

    public static AccountResponse toResponse(
            PaymentAccount account) {

        return AccountResponse.builder()
                .acctId(account.getAcctId())
                .customerId(account.getCustomerId())
                .accountName(account.getAccountName())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .openDate(account.getOpenDate())
                .build();
    }
}
