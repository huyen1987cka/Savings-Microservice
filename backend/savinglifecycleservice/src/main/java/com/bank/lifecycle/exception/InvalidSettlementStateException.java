package com.bank.lifecycle.exception;

import lombok.Getter;

@Getter
public class InvalidSettlementStateException extends RuntimeException {

    private final String errorCode;

    public InvalidSettlementStateException(String message) {
        super(message);
        this.errorCode = "INVALID_SETTLEMENT_STATE";
    }

    public InvalidSettlementStateException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
