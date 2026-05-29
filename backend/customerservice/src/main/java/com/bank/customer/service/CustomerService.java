package com.bank.customer.service;

import com.bank.customer.dto.request.CreateCustomerRequest;
import com.bank.customer.dto.request.UpdateCustomerRequest;
import com.bank.customer.dto.response.CustomerResponse;

import java.util.List;

public interface CustomerService {

    CustomerResponse create(CreateCustomerRequest request);

    CustomerResponse findByCustomerCode(String customerCode);

    List<CustomerResponse> findAll();

    CustomerResponse update(String customerCode, UpdateCustomerRequest request);

    CustomerResponse delete(String customerCode);
}
