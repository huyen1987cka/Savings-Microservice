package com.bank.savingscontract.service;

import com.bank.savingscontract.dto.request.CreateSavingsContractRequest;
import com.bank.savingscontract.dto.request.UpdateSavingsContractRequest;
import com.bank.savingscontract.dto.response.SavingsContractResponse;

import java.util.List;

public interface SavingsContractService {

    SavingsContractResponse create(CreateSavingsContractRequest request);

    List<SavingsContractResponse> findAll();

    List<SavingsContractResponse> findByAcctId(String acctId);

    SavingsContractResponse update(String savingsAccount, UpdateSavingsContractRequest request);

    SavingsContractResponse delete(String savingsAccount);
}
