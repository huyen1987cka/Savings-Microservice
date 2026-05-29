package com.bank.auth.exception;

public class DuplicateLoginCodeException extends RuntimeException {

    public DuplicateLoginCodeException(String loginCode) {
        super("Login code already exists: " + loginCode);
    }
}
