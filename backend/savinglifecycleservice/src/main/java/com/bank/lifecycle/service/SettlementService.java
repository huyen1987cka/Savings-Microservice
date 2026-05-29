package com.bank.lifecycle.service;

import com.bank.lifecycle.dto.request.CreateSettlementRequest;
import com.bank.lifecycle.dto.response.SettlementResponse;

import java.util.List;

public interface SettlementService {

    SettlementResponse createSettlement(CreateSettlementRequest request);

    List<SettlementResponse> findAll();

    SettlementResponse findByTransactionNumber(String transactionNumber);
}
