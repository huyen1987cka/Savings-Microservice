package com.bank.auth.mapper;

import com.bank.auth.dto.request.CreateAuthCredentialRequest;
import com.bank.auth.dto.response.AuthCredentialResponse;
import com.bank.auth.entity.AuthCredential;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps between AuthCredential entity and DTOs.
 * Password is never included in response mappings.
 */
@Component
public class AuthCredentialMapper {

    /**
     * Converts a CreateAuthCredentialRequest to an AuthCredential entity.
     * Note: password is mapped as-is (plain text). Encoding is handled by the service layer.
     */
    public AuthCredential toEntity(CreateAuthCredentialRequest request) {
        return AuthCredential.builder()
                .loginCode(request.loginCode())
                .password(request.password())
                .build();
    }

    /**
     * Converts an AuthCredential entity to an AuthCredentialResponse.
     * Password is intentionally excluded from the response.
     */
    public AuthCredentialResponse toResponse(AuthCredential entity) {
        return new AuthCredentialResponse(
                entity.getId(),
                entity.getLoginCode(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Converts a list of AuthCredential entities to a list of AuthCredentialResponse DTOs.
     * Password is intentionally excluded from all responses.
     */
    public List<AuthCredentialResponse> toResponseList(List<AuthCredential> entities) {
        return entities.stream()
                .map(this::toResponse)
                .toList();
    }
}
