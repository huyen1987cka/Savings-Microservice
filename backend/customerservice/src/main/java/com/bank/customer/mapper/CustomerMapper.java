package com.bank.customer.mapper;

import com.bank.customer.dto.request.CreateCustomerRequest;
import com.bank.customer.dto.response.CustomerResponse;
import com.bank.customer.entity.Customer;
import com.bank.customer.entity.CustomerStatus;

import java.time.LocalDate;

public class CustomerMapper {

    public static CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .customerCode(customer.getCustomerCode())
                .customerName(customer.getCustomerName())
                .documentNumber(customer.getDocumentNumber())
                .documentType(customer.getDocumentType())
                .customerType(customer.getCustomerType())
                .dateOfBirth(customer.getDateOfBirth())
                .placeOfBirth(customer.getPlaceOfBirth())
                .gender(customer.getGender())
                .address(customer.getAddress())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .status(customer.getStatus())
                .createdDate(customer.getCreatedDate())
                .build();
    }

    public static Customer toEntity(CreateCustomerRequest request) {
        return Customer.builder()
                .customerName(request.getCustomerName())
                .documentNumber(request.getDocumentNumber())
                .documentType(request.getDocumentType())
                .customerType(request.getCustomerType())
                .dateOfBirth(request.getDateOfBirth())
                .placeOfBirth(request.getPlaceOfBirth())
                .gender(request.getGender())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .status(CustomerStatus.ACTIVE)
                .createdDate(LocalDate.now())
                .build();
    }
}
