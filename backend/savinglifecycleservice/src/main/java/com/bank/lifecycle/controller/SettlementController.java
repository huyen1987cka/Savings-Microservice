package com.bank.lifecycle.controller;

import com.bank.lifecycle.dto.request.CreateSettlementRequest;
import com.bank.lifecycle.dto.response.SettlementResponse;
import com.bank.lifecycle.service.SettlementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping
    public ResponseEntity<SettlementResponse> create(
            @Valid @RequestBody CreateSettlementRequest request) {
        SettlementResponse response = settlementService.createSettlement(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SettlementResponse>> getAll() {
        List<SettlementResponse> responses = settlementService.findAll();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{transactionNumber}")
    public ResponseEntity<SettlementResponse> getByTransactionNumber(
            @PathVariable String transactionNumber) {
        SettlementResponse response = settlementService.findByTransactionNumber(transactionNumber);
        return ResponseEntity.ok(response);
    }
}
