package com.bank.auth.dto.response;

import java.util.List;

public record ErrorResponse(
    String timestamp,
    int status,
    String error,
    String message,
    String path,
    List<FieldError> fieldErrors
) {}
