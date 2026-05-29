package com.bank.customer.exception;

import lombok.Getter;

@Getter
public class DuplicateCustomerException extends RuntimeException {

    private final String errorCode;

    public DuplicateCustomerException(String message) {
        super(message);
        this.errorCode = "DUPLICATE_CUSTOMER";
    }

    public DuplicateCustomerException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
