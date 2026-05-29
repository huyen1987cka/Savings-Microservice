package com.bank.interestcalculation.exception;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class FieldError {

    private String field;
    private String message;
}
