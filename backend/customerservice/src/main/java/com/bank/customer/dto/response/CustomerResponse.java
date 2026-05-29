package com.bank.customer.dto.response;

import com.bank.customer.entity.CustomerStatus;
import com.bank.customer.entity.CustomerType;
import com.bank.customer.entity.DocumentType;
import com.bank.customer.entity.Gender;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Builder
@Getter
@Setter
public class CustomerResponse {

    private String customerCode;

    private String customerName;

    private String documentNumber;

    private DocumentType documentType;

    private CustomerType customerType;

    private LocalDate dateOfBirth;

    private String placeOfBirth;

    private Gender gender;

    private String address;

    private String phone;

    private String email;

    private CustomerStatus status;

    private LocalDate createdDate;
}
