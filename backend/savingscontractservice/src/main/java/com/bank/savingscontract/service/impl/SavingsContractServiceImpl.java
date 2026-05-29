package com.bank.savingscontract.service.impl;

import com.bank.savingscontract.dto.request.CreateSavingsContractRequest;
import com.bank.savingscontract.dto.request.UpdateSavingsContractRequest;
import com.bank.savingscontract.dto.response.SavingsContractResponse;
import com.bank.savingscontract.entity.ContractStatus;
import com.bank.savingscontract.entity.SavingsContract;
import com.bank.savingscontract.exception.InvalidContractStateException;
import com.bank.savingscontract.exception.SavingsContractNotFoundException;
import com.bank.savingscontract.mapper.SavingsContractMapper;
import com.bank.savingscontract.repository.SavingsContractRepository;
import com.bank.savingscontract.service.SavingsContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SavingsContractServiceImpl implements SavingsContractService {

    private final SavingsContractRepository repository;

    @Override
    public SavingsContractResponse create(CreateSavingsContractRequest request) {
        SavingsContract contract = SavingsContract.builder()
                .savingsAccount(request.getSavingsAccount())
                .currency(request.getCurrency())
                .term(request.getTerm())
                .termType(request.getTermType())
                .productType(request.getProductType())
                .interestRate(request.getInterestRate())
                .interestPaymentMethod(request.getInterestPaymentMethod())
                .acctId(request.getAcctId())
                .customerId(request.getCustomerId())
                .acctCurr(request.getAcctCurr())
                .tranDate(request.getTranDate())
                .tranId(request.getTranId())
                .dueDate(request.getDueDate())
                .openDate(request.getOpenDate())
                .principalAmount(request.getPrincipalAmount())
                .status(ContractStatus.ACTIVE)
                .build();
        return SavingsContractMapper.toResponse(repository.save(contract));
    }

    @Override
    public List<SavingsContractResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(SavingsContractMapper::toResponse)
                .toList();
    }

    @Override
    public List<SavingsContractResponse> findByAcctId(String acctId) {
        if (acctId == null || acctId.isBlank()) {
            throw new IllegalArgumentException("AcctId must not be null or blank");
        }

        List<SavingsContract> contracts = repository.findByAcctId(acctId);

        if (contracts.isEmpty()) {
            throw new SavingsContractNotFoundException(
                    "No savings contracts found for acctId: " + acctId);
        }

        return contracts.stream()
                .map(SavingsContractMapper::toResponse)
                .toList();
    }

    @Override
    public SavingsContractResponse update(String savingsAccount, UpdateSavingsContractRequest request) {
        SavingsContract contract = repository.findById(savingsAccount)
                .orElseThrow(() -> new SavingsContractNotFoundException(
                        "Savings contract not found: " + savingsAccount));

        if (contract.getStatus() == ContractStatus.CLOSED) {
            throw new InvalidContractStateException(
                    "Cannot modify a closed savings contract: " + savingsAccount);
        }

        contract.setCurrency(request.getCurrency());
        contract.setTerm(request.getTerm());
        contract.setTermType(request.getTermType());
        contract.setProductType(request.getProductType());
        contract.setInterestRate(request.getInterestRate());
        contract.setInterestPaymentMethod(request.getInterestPaymentMethod());
        contract.setAcctId(request.getAcctId());
        contract.setAcctCurr(request.getAcctCurr());

        return SavingsContractMapper.toResponse(repository.save(contract));
    }

    @Override
    public SavingsContractResponse delete(String savingsAccount) {
        SavingsContract contract = repository.findById(savingsAccount)
                .orElseThrow(() -> new SavingsContractNotFoundException(
                        "Savings contract not found: " + savingsAccount));

        if (contract.getStatus() == ContractStatus.CLOSED) {
            throw new InvalidContractStateException(
                    "Savings contract is already closed: " + savingsAccount);
        }

        contract.setStatus(ContractStatus.CLOSED);

        return SavingsContractMapper.toResponse(repository.save(contract));
    }
}
