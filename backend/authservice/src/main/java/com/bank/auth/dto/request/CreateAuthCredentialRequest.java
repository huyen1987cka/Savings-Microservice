package com.bank.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAuthCredentialRequest(
    @NotBlank @Size(max = 50) String loginCode,
    @NotBlank @Size(min = 8, max = 72) String password
) {}
