package com.bank.auth.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PasswordValidatorTest {

    private PasswordValidator validator;
    private ConstraintValidatorContext context;
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;

    @BeforeEach
    void setUp() {
        validator = new PasswordValidator();
        context = mock(ConstraintValidatorContext.class);
        violationBuilder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(violationBuilder);
    }

    @Test
    @DisplayName("Should accept null password (for optional update)")
    void shouldAcceptNullPassword() {
        assertThat(validator.isValid(null, context)).isTrue();
        verify(context, never()).disableDefaultConstraintViolation();
    }

    @Test
    @DisplayName("Should accept valid password meeting all requirements")
    void shouldAcceptValidPassword() {
        assertThat(validator.isValid("Password1", context)).isTrue();
        assertThat(validator.isValid("Abcdefg1", context)).isTrue();
        assertThat(validator.isValid("MyStr0ngPass", context)).isTrue();
    }

    @Test
    @DisplayName("Should reject password shorter than 8 characters")
    void shouldRejectShortPassword() {
        assertThat(validator.isValid("Pass1", context)).isFalse();

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(context).buildConstraintViolationWithTemplate(messageCaptor.capture());
        assertThat(messageCaptor.getValue()).contains("at least 8 characters");
    }

    @Test
    @DisplayName("Should reject password longer than 72 characters")
    void shouldRejectLongPassword() {
        String longPassword = "A1" + "a".repeat(71); // 73 chars total
        assertThat(validator.isValid(longPassword, context)).isFalse();

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(context).buildConstraintViolationWithTemplate(messageCaptor.capture());
        assertThat(messageCaptor.getValue()).contains("at most 72 characters");
    }

    @Test
    @DisplayName("Should reject password without uppercase letter")
    void shouldRejectPasswordWithoutUppercase() {
        assertThat(validator.isValid("password1", context)).isFalse();

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(context).buildConstraintViolationWithTemplate(messageCaptor.capture());
        assertThat(messageCaptor.getValue()).contains("at least one uppercase letter");
    }

    @Test
    @DisplayName("Should reject password without lowercase letter")
    void shouldRejectPasswordWithoutLowercase() {
        assertThat(validator.isValid("PASSWORD1", context)).isFalse();

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(context).buildConstraintViolationWithTemplate(messageCaptor.capture());
        assertThat(messageCaptor.getValue()).contains("at least one lowercase letter");
    }

    @Test
    @DisplayName("Should reject password without digit")
    void shouldRejectPasswordWithoutDigit() {
        assertThat(validator.isValid("Password", context)).isFalse();

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(context).buildConstraintViolationWithTemplate(messageCaptor.capture());
        assertThat(messageCaptor.getValue()).contains("at least one digit");
    }

    @Test
    @DisplayName("Should collect all unmet requirements in a single message")
    void shouldCollectAllViolationsInSingleMessage() {
        // "abc" is too short, no uppercase, no digit
        assertThat(validator.isValid("abc", context)).isFalse();

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(context).buildConstraintViolationWithTemplate(messageCaptor.capture());
        String message = messageCaptor.getValue();

        assertThat(message).contains("at least 8 characters");
        assertThat(message).contains("at least one uppercase letter");
        assertThat(message).contains("at least one digit");
        assertThat(message).doesNotContain("at least one lowercase letter");
    }

    @Test
    @DisplayName("Should report multiple violations together for all-uppercase short password")
    void shouldReportMultipleViolationsForAllUppercaseShort() {
        // "AB" is too short, no lowercase, no digit
        assertThat(validator.isValid("AB", context)).isFalse();

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(context).buildConstraintViolationWithTemplate(messageCaptor.capture());
        String message = messageCaptor.getValue();

        assertThat(message).contains("at least 8 characters");
        assertThat(message).contains("at least one lowercase letter");
        assertThat(message).contains("at least one digit");
        assertThat(message).doesNotContain("at least one uppercase letter");
    }

    @Test
    @DisplayName("Should accept password at exactly minimum length boundary")
    void shouldAcceptPasswordAtMinLength() {
        // Exactly 8 characters with all requirements met
        assertThat(validator.isValid("Abcdef1x", context)).isTrue();
    }

    @Test
    @DisplayName("Should accept password at exactly maximum length boundary")
    void shouldAcceptPasswordAtMaxLength() {
        // Exactly 72 characters with all requirements met
        String password = "A1" + "a".repeat(70); // 72 chars
        assertThat(validator.isValid(password, context)).isTrue();
    }
}
