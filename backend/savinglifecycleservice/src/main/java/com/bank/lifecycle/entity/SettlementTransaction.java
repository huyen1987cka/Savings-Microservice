package com.bank.lifecycle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "settlement_transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementTransaction {

    @Id
    @Column(name = "transaction_number", length = 20)
    private String transactionNumber;

    @Column(name = "execution_date", nullable = false)
    private LocalDate executionDate;

    @Column(name = "savings_account", length = 20, nullable = false)
    private String savingsAccount;

    @Column(name = "settlement_date", nullable = false)
    private LocalDate settlementDate;

    @Column(name = "payment_account_number", length = 10, nullable = false)
    private String paymentAccountNumber;

    @Column(name = "settlement_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal settlementAmount;

    @Column(name = "settlement_type", length = 50, nullable = false)
    private String settlementType;

    @Column(length = 255)
    private String description;

    @Column(length = 10, nullable = false)
    private String currency;

    @Column(name = "accounting_date", nullable = false)
    private LocalDate accountingDate;

    @Column(name = "interest_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal interestAmount;
}
