package com.bank.customer.exception;

import lombok.Getter;

@Getter
public class CustomerNotFoundException extends RuntimeException {

    private final String errorCode;

    public CustomerNotFoundException(String message) {
        super(message);
        this.errorCode = "CUSTOMER_NOT_FOUND";
    }

    public CustomerNotFoundException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
