package com.bank.customer.controller;

import com.bank.customer.dto.request.CreateCustomerRequest;
import com.bank.customer.dto.request.UpdateCustomerRequest;
import com.bank.customer.dto.response.CustomerResponse;
import com.bank.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponse> create(
            @Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse response = customerService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAll() {
        List<CustomerResponse> responses = customerService.findAll();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{customerCode}")
    public ResponseEntity<CustomerResponse> getByCustomerCode(
            @PathVariable String customerCode) {
        CustomerResponse response = customerService.findByCustomerCode(customerCode);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{customerCode}")
    public ResponseEntity<CustomerResponse> update(
            @PathVariable String customerCode,
            @Valid @RequestBody UpdateCustomerRequest request) {
        CustomerResponse response = customerService.update(customerCode, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{customerCode}")
    public ResponseEntity<CustomerResponse> delete(
            @PathVariable String customerCode) {
        CustomerResponse response = customerService.delete(customerCode);
        return ResponseEntity.ok(response);
    }
}
