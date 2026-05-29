package com.bank.account.controller;

import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.request.UpdateAccountRequest;
import com.bank.account.dto.response.AccountResponse;
import com.bank.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService service;

    @PostMapping
    public AccountResponse create(
            @Valid
            @RequestBody
            CreateAccountRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<AccountResponse> getAll(
            @RequestParam(required = false) String customerId) {
        if (customerId != null && !customerId.isBlank()) {
            return service.findByCustomerId(customerId);
        }
        return service.findAll();
    }

    @GetMapping("/{acctId}")
    public AccountResponse getByAcctId(
            @PathVariable String acctId) {
        return service.findByAcctId(acctId);
    }

    @PutMapping("/{acctId}")
    public AccountResponse update(
            @PathVariable String acctId,
            @Valid @RequestBody UpdateAccountRequest request) {
        return service.update(acctId, request);
    }

    @DeleteMapping("/{acctId}")
    public void delete(
            @PathVariable String acctId) {
        service.delete(acctId);
    }
}
