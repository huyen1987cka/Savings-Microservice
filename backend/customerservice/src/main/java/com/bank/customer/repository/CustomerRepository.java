package com.bank.customer.repository;

import com.bank.customer.entity.Customer;
import com.bank.customer.entity.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    Optional<Customer> findByDocumentNumberAndDocumentType(String documentNumber, DocumentType documentType);

    boolean existsByCustomerCode(String customerCode);

    List<Customer> findAllByOrderByCreatedDateDesc();
}
