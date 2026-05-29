package com.bank.lifecycle.exception;

import lombok.Getter;

@Getter
public class SettlementNotFoundException extends RuntimeException {

    private final String errorCode;

    public SettlementNotFoundException(String message) {
        super(message);
        this.errorCode = "SETTLEMENT_NOT_FOUND";
    }

    public SettlementNotFoundException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
