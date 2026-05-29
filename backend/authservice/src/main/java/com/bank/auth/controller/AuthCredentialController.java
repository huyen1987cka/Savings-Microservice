package com.bank.auth.controller;

import com.bank.auth.dto.request.CreateAuthCredentialRequest;
import com.bank.auth.dto.request.UpdateAuthCredentialRequest;
import com.bank.auth.dto.response.AuthCredentialResponse;
import com.bank.auth.service.AuthCredentialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth-credentials")
@RequiredArgsConstructor
public class AuthCredentialController {

    private final AuthCredentialService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthCredentialResponse create(
            @Valid @RequestBody CreateAuthCredentialRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<AuthCredentialResponse> getAll(
            @RequestParam(name = "loginCode", required = false) String loginCode) {
        return service.findAll(loginCode);
    }

    @GetMapping("/{id}")
    public AuthCredentialResponse getById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public AuthCredentialResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAuthCredentialRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
