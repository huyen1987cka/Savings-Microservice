package com.bank.interestcalculation.exception;

import lombok.Getter;

@Getter
public class InvalidContractStateException extends RuntimeException {

    private final String errorCode;

    public InvalidContractStateException(String message) {
        super(message);
        this.errorCode = "INVALID_CONTRACT_STATE";
    }

    public InvalidContractStateException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
