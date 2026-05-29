package com.bank.savingscontract.controller;

import com.bank.savingscontract.dto.request.CreateSavingsContractRequest;
import com.bank.savingscontract.dto.request.UpdateSavingsContractRequest;
import com.bank.savingscontract.dto.response.SavingsContractResponse;
import com.bank.savingscontract.service.SavingsContractService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/savings-contracts")
@RequiredArgsConstructor
public class SavingsContractController {

    private final SavingsContractService service;

    @PostMapping
    public ResponseEntity<SavingsContractResponse> create(
            @Valid @RequestBody CreateSavingsContractRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<SavingsContractResponse>> getAll(
            @RequestParam(required = false) String acctId) {
        if (acctId != null && !acctId.isBlank()) {
            return ResponseEntity.ok(service.findByAcctId(acctId));
        }
        return ResponseEntity.ok(service.findAll());
    }

    @PutMapping("/{savingsAccount}")
    public ResponseEntity<SavingsContractResponse> update(
            @PathVariable String savingsAccount,
            @Valid @RequestBody UpdateSavingsContractRequest request) {
        return ResponseEntity.ok(service.update(savingsAccount, request));
    }

    @DeleteMapping("/{savingsAccount}")
    public ResponseEntity<SavingsContractResponse> delete(
            @PathVariable String savingsAccount) {
        return ResponseEntity.ok(service.delete(savingsAccount));
    }
}
