package com.bank.lifecycle.exception;

import lombok.Getter;

@Getter
public class ExternalServiceException extends RuntimeException {

    private final String errorCode;

    public ExternalServiceException(String message) {
        super(message);
        this.errorCode = "SERVICE_UNAVAILABLE";
    }

    public ExternalServiceException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
