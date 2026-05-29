package com.bank.auth.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record AuthCredentialResponse(
    UUID id,
    String loginCode,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
