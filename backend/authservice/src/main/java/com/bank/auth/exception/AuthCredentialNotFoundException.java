package com.bank.auth.exception;

import java.util.UUID;

public class AuthCredentialNotFoundException extends RuntimeException {

    public AuthCredentialNotFoundException(UUID id) {
        super("Auth credential not found with id: " + id);
    }
}
