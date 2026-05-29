package com.bank.auth.service.impl;

import com.bank.auth.dto.request.CreateAuthCredentialRequest;
import com.bank.auth.dto.request.UpdateAuthCredentialRequest;
import com.bank.auth.dto.response.AuthCredentialResponse;
import com.bank.auth.entity.AuthCredential;
import com.bank.auth.exception.AuthCredentialNotFoundException;
import com.bank.auth.exception.DuplicateLoginCodeException;
import com.bank.auth.mapper.AuthCredentialMapper;
import com.bank.auth.repository.AuthCredentialRepository;
import com.bank.auth.service.AuthCredentialService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthCredentialServiceImpl implements AuthCredentialService {

    private final AuthCredentialRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthCredentialMapper mapper;

    @Override
    public AuthCredentialResponse create(CreateAuthCredentialRequest request) {
        if (repository.existsByLoginCode(request.loginCode())) {
            throw new DuplicateLoginCodeException(request.loginCode());
        }

        AuthCredential entity = mapper.toEntity(request);
        entity.setPassword(passwordEncoder.encode(request.password()));

        AuthCredential saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    @Override
    public AuthCredentialResponse findById(UUID id) {
        AuthCredential entity = repository.findById(id)
                .orElseThrow(() -> new AuthCredentialNotFoundException(id));
        return mapper.toResponse(entity);
    }

    @Override
    public List<AuthCredentialResponse> findAll(String loginCodeFilter) {
        List<AuthCredential> entities;

        if (loginCodeFilter != null && !loginCodeFilter.isBlank()) {
            entities = repository.findByLoginCodeContainingIgnoreCase(loginCodeFilter);
        } else {
            entities = repository.findAll();
        }

        return mapper.toResponseList(entities);
    }

    @Override
    public AuthCredentialResponse update(UUID id, UpdateAuthCredentialRequest request) {
        AuthCredential entity = repository.findById(id)
                .orElseThrow(() -> new AuthCredentialNotFoundException(id));

        if (repository.existsByLoginCodeAndIdNot(request.loginCode(), id)) {
            throw new DuplicateLoginCodeException(request.loginCode());
        }

        entity.setLoginCode(request.loginCode());

        if (request.password() != null) {
            entity.setPassword(passwordEncoder.encode(request.password()));
        }
        // If password is null, preserve existing encoded password unchanged

        AuthCredential saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    @Override
    public void delete(UUID id) {
        AuthCredential entity = repository.findById(id)
                .orElseThrow(() -> new AuthCredentialNotFoundException(id));
        repository.delete(entity);
    }
}
