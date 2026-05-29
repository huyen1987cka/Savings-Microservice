package com.bank.transaction.service;

import com.bank.transaction.dto.request.CreateTransactionRequest;
import com.bank.transaction.dto.request.UpdateTransactionRequest;
import com.bank.transaction.dto.response.TransactionResponse;

import java.time.LocalDate;
import java.util.List;

public interface TransactionService {

    TransactionResponse create(CreateTransactionRequest request);

    TransactionResponse findByTranIdAndDate(String tranId, LocalDate tranDate);

    List<TransactionResponse> findAll();

    TransactionResponse updateByTranId(String tranId, UpdateTransactionRequest request);

    void deleteByTranId(String tranId);
}
