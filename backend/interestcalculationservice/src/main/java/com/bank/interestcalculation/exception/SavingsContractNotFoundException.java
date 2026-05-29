package com.bank.interestcalculation.exception;

import lombok.Getter;

@Getter
public class SavingsContractNotFoundException extends RuntimeException {

    private final String errorCode;

    public SavingsContractNotFoundException(String message) {
        super(message);
        this.errorCode = "SAVINGS_CONTRACT_NOT_FOUND";
    }

    public SavingsContractNotFoundException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
