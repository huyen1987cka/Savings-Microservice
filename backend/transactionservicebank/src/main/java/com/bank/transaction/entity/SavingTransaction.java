package com.bank.transaction.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "saving_transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavingTransaction {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 36)
    private String requestUuid;

    @Column(length = 20)
    private String customerId;

    @Column(nullable = false, unique = true, length = 10)
    private String acctId;

    @Column(nullable = false, length = 10)
    private String acctCurr;

    @Column(nullable = false)
    private LocalDate tranDate;

    @Column(nullable = false, unique = true, length = 6)
    private String tranId;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private LocalDate openDate;

    @Column(nullable = false, length = 50)
    private String paymentAccount;

    @Column(nullable = false)
    private BigDecimal depositAmount;

    @Column(nullable = false)
    private Integer tenorValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TenorType tenorType;

    @Column(nullable = false, length = 50)
    private String productType;

    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal interestRate;

    @Column(nullable = false, length = 50)
    private String interestPayoutMethod;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }
}
