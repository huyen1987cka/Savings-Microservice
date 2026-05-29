package com.bank.customer.exception;

import lombok.Getter;

@Getter
public class InvalidCustomerStateException extends RuntimeException {

    private final String errorCode;

    public InvalidCustomerStateException(String message) {
        super(message);
        this.errorCode = "INVALID_CUSTOMER_STATE";
    }

    public InvalidCustomerStateException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
