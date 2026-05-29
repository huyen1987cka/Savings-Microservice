package com.bank.interestcalculation.exception;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class ErrorResponse {

    private String errorCode;
    private String message;
    private LocalDateTime timestamp;
    private List<FieldError> fieldErrors;
}
