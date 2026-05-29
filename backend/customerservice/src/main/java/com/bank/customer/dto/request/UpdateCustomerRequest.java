package com.bank.customer.dto.request;

import com.bank.customer.entity.CustomerType;
import com.bank.customer.entity.DocumentType;
import com.bank.customer.entity.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCustomerRequest {

    @Size(max = 100, message = "Customer name must not exceed 100 characters")
    private String customerName;

    @Size(max = 20, message = "Document number must not exceed 20 characters")
    private String documentNumber;

    private DocumentType documentType;

    private CustomerType customerType;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private String placeOfBirth;

    private Gender gender;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @Size(max = 15, message = "Phone must not exceed 15 characters")
    @Pattern(regexp = "^[0-9]+$", message = "Phone must contain only numeric characters")
    private String phone;

    @Email(message = "Email must be a valid email address")
    private String email;
}
