package com.bank.auth.service;

import com.bank.auth.dto.request.CreateAuthCredentialRequest;
import com.bank.auth.dto.request.UpdateAuthCredentialRequest;
import com.bank.auth.dto.response.AuthCredentialResponse;

import java.util.List;
import java.util.UUID;

public interface AuthCredentialService {

    AuthCredentialResponse create(CreateAuthCredentialRequest request);

    AuthCredentialResponse findById(UUID id);

    List<AuthCredentialResponse> findAll(String loginCodeFilter);

    AuthCredentialResponse update(UUID id, UpdateAuthCredentialRequest request);

    void delete(UUID id);
}
