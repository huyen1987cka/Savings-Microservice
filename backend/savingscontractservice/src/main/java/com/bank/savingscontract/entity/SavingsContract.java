package com.bank.savingscontract.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "savings_contracts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavingsContract {

    @Id
    @Column(name = "savings_account", length = 20)
    private String savingsAccount;

    @Column(length = 10, nullable = false)
    private String currency;

    @Column(nullable = false)
    private Integer term;

    @Enumerated(EnumType.STRING)
    @Column(name = "term_type", length = 10, nullable = false)
    private TermType termType;

    @Column(name = "product_type", length = 50, nullable = false)
    private String productType;

    @Column(name = "interest_rate", precision = 8, scale = 4, nullable = false)
    private BigDecimal interestRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "interest_payment_method", length = 20, nullable = false)
    private InterestPaymentMethod interestPaymentMethod;

    @Column(name = "acct_id", length = 10, nullable = false)
    private String acctId;

    @Column(name = "customer_id", length = 20)
    private String customerId;

    @Column(name = "acct_curr", length = 10, nullable = false)
    private String acctCurr;

    @Column(name = "tran_date", nullable = false)
    private LocalDate tranDate;

    @Column(name = "tran_id", length = 50, nullable = false)
    private String tranId;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "open_date", nullable = false)
    private LocalDate openDate;

    @Column(name = "principal_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal principalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status;
}
