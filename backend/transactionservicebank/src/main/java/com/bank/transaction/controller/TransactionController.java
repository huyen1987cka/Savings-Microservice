package com.bank.transaction.controller;

import com.bank.transaction.dto.request.CreateTransactionRequest;
import com.bank.transaction.dto.request.UpdateTransactionRequest;
import com.bank.transaction.dto.response.TransactionResponse;
import com.bank.transaction.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping
    public TransactionResponse create(@Valid @RequestBody CreateTransactionRequest request) {
        return service.create(request);
    }

    @GetMapping("/search")
    public TransactionResponse getByTranIdAndDate(
            @RequestParam String tranId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tranDate) {
        return service.findByTranIdAndDate(tranId, tranDate);
    }

    @GetMapping
    public List<TransactionResponse> getAll() {
        return service.findAll();
    }

    @PutMapping("/{tranId}")
    public TransactionResponse updateByTranId(
            @PathVariable String tranId,
            @Valid @RequestBody UpdateTransactionRequest request) {
        return service.updateByTranId(tranId, request);
    }

    @DeleteMapping("/{tranId}")
    public void deleteByTranId(@PathVariable String tranId) {
        service.deleteByTranId(tranId);
    }
}
