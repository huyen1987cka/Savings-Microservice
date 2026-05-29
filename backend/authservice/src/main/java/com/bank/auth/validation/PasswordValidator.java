package com.bank.auth.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.ArrayList;
import java.util.List;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 72;

    @Override
    public void initialize(ValidPassword constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        // Allow null passwords (for UpdateAuthCredentialRequest where password is optional)
        if (password == null) {
            return true;
        }

        List<String> violations = new ArrayList<>();

        if (password.length() < MIN_LENGTH) {
            violations.add("at least " + MIN_LENGTH + " characters");
        }

        if (password.length() > MAX_LENGTH) {
            violations.add("at most " + MAX_LENGTH + " characters");
        }

        if (!password.chars().anyMatch(Character::isUpperCase)) {
            violations.add("at least one uppercase letter");
        }

        if (!password.chars().anyMatch(Character::isLowerCase)) {
            violations.add("at least one lowercase letter");
        }

        if (!password.chars().anyMatch(Character::isDigit)) {
            violations.add("at least one digit");
        }

        if (!violations.isEmpty()) {
            context.disableDefaultConstraintViolation();
            String message = "Password must contain " + String.join(", ", violations);
            context.buildConstraintViolationWithTemplate(message)
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}
