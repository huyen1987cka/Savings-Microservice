package com.bank.customer.service.impl;

import com.bank.customer.dto.request.CreateCustomerRequest;
import com.bank.customer.dto.request.UpdateCustomerRequest;
import com.bank.customer.dto.response.CustomerResponse;
import com.bank.customer.entity.Customer;
import com.bank.customer.entity.CustomerStatus;
import com.bank.customer.exception.CustomerNotFoundException;
import com.bank.customer.exception.DuplicateCustomerException;
import com.bank.customer.exception.InvalidCustomerStateException;
import com.bank.customer.mapper.CustomerMapper;
import com.bank.customer.repository.CustomerRepository;
import com.bank.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository repository;
    private static final SecureRandom RNG = new SecureRandom();
    private static final int MAX_CODE_GENERATION_RETRIES = 5;

    @Override
    public CustomerResponse create(CreateCustomerRequest request) {
        // Check for duplicate document (documentNumber + documentType)
        repository.findByDocumentNumberAndDocumentType(
                request.getDocumentNumber(), request.getDocumentType()
        ).ifPresent(existing -> {
            throw new DuplicateCustomerException(
                    "Customer with document number '" + request.getDocumentNumber()
                            + "' and document type '" + request.getDocumentType() + "' already exists");
        });

        // Generate unique 9-digit customer code
        String customerCode = generateUniqueCustomerCode();

        // Map request to entity and set generated code
        Customer customer = CustomerMapper.toEntity(request);
        customer.setCustomerCode(customerCode);

        // Persist and return response
        Customer saved = repository.save(customer);
        return CustomerMapper.toResponse(saved);
    }

    @Override
    public CustomerResponse findByCustomerCode(String customerCode) {
        // Validate 9-digit format
        if (customerCode == null || !customerCode.matches("^[0-9]{9}$")) {
            throw new InvalidCustomerStateException(
                    "Customer code must be exactly 9 numeric digits", "VALIDATION_ERROR");
        }

        Customer customer = repository.findById(customerCode)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer with code '" + customerCode + "' not found"));

        return CustomerMapper.toResponse(customer);
    }

    @Override
    public List<CustomerResponse> findAll() {
        return repository.findAllByOrderByCreatedDateDesc()
                .stream()
                .map(CustomerMapper::toResponse)
                .toList();
    }

    @Override
    public CustomerResponse update(String customerCode, UpdateCustomerRequest request) {
        Customer customer = repository.findById(customerCode)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer with code '" + customerCode + "' not found"));

        // Partial update: only update fields that are provided (non-null)
        if (request.getCustomerName() != null) {
            customer.setCustomerName(request.getCustomerName());
        }
        if (request.getDocumentNumber() != null) {
            customer.setDocumentNumber(request.getDocumentNumber());
        }
        if (request.getDocumentType() != null) {
            customer.setDocumentType(request.getDocumentType());
        }
        if (request.getCustomerType() != null) {
            customer.setCustomerType(request.getCustomerType());
        }
        if (request.getDateOfBirth() != null) {
            customer.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getPlaceOfBirth() != null) {
            customer.setPlaceOfBirth(request.getPlaceOfBirth());
        }
        if (request.getGender() != null) {
            customer.setGender(request.getGender());
        }
        if (request.getAddress() != null) {
            customer.setAddress(request.getAddress());
        }
        if (request.getPhone() != null) {
            customer.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            customer.setEmail(request.getEmail());
        }

        // customerCode, status, and createdDate are NOT modified

        Customer saved = repository.save(customer);
        return CustomerMapper.toResponse(saved);
    }

    @Override
    public CustomerResponse delete(String customerCode) {
        Customer customer = repository.findById(customerCode)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer with code '" + customerCode + "' not found"));

        // Reject if already CLOSED
        if (customer.getStatus() == CustomerStatus.CLOSED) {
            throw new InvalidCustomerStateException(
                    "Customer with code '" + customerCode + "' is already closed");
        }

        // Soft delete: set status to CLOSED
        customer.setStatus(CustomerStatus.CLOSED);
        Customer saved = repository.save(customer);
        return CustomerMapper.toResponse(saved);
    }

    private String generateUniqueCustomerCode() {
        for (int i = 0; i < MAX_CODE_GENERATION_RETRIES; i++) {
            String candidate = generateRandom9Digits();
            if (!repository.existsByCustomerCode(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Failed to generate unique Customer_Code after "
                + MAX_CODE_GENERATION_RETRIES + " attempts");
    }

    private String generateRandom9Digits() {
        // Generate a number in range 1 to 999999999 (i.e., 000000001 to 999999999)
        int number = RNG.nextInt(999_999_999) + 1;
        return String.format("%09d", number);
    }
}
