package com.bank.account.service;

import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.request.UpdateAccountRequest;
import com.bank.account.dto.response.AccountResponse;

import java.util.List;

public interface AccountService {

    AccountResponse create(
            CreateAccountRequest request);

    AccountResponse findByAcctId(String acctId);

    List<AccountResponse> findAll();

    List<AccountResponse> findByCustomerId(String customerId);

    AccountResponse update(String acctId, UpdateAccountRequest request);

    void delete(String acctId);
}
