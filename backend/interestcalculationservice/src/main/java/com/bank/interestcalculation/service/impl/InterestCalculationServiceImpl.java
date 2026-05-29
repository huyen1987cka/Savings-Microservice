package com.bank.interestcalculation.service.impl;

import com.bank.interestcalculation.dto.request.InterestCalculationRequest;
import com.bank.interestcalculation.dto.response.InterestCalculationResponse;
import com.bank.interestcalculation.entity.ContractStatus;
import com.bank.interestcalculation.entity.SavingsContract;
import com.bank.interestcalculation.exception.InvalidContractStateException;
import com.bank.interestcalculation.exception.SavingsContractNotFoundException;
import com.bank.interestcalculation.mapper.InterestCalculationMapper;
import com.bank.interestcalculation.repository.SavingsContractRepository;
import com.bank.interestcalculation.service.InterestCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

@Service
@RequiredArgsConstructor
public class InterestCalculationServiceImpl implements InterestCalculationService {

    private final SavingsContractRepository savingsContractRepository;

    @Override
    public InterestCalculationResponse calculate(InterestCalculationRequest request) {
        // 1. Retrieve savings contract by savingsAccount
        SavingsContract contract = savingsContractRepository.findById(request.getSavingsAccount())
                .orElseThrow(() -> new SavingsContractNotFoundException(
                        "Savings contract not found with account: " + request.getSavingsAccount()));

        // 2. Throw InvalidContractStateException if status is CLOSED
        if (contract.getStatus() == ContractStatus.CLOSED) {
            throw new InvalidContractStateException(
                    "Savings contract is already closed: " + request.getSavingsAccount());
        }

        // 3. Validate settlementDate >= openDate
        LocalDate openDate = contract.getOpenDate();
        LocalDate settlementDate = request.getSettlementDate();

        if (settlementDate.isBefore(openDate)) {
            throw new InvalidContractStateException(
                    "Settlement date cannot be before open date. Open date: " + openDate
                            + ", Settlement date: " + settlementDate);
        }

        // 4. If settlement date equals open date, interest = 0
        if (settlementDate.isEqual(openDate)) {
            return InterestCalculationMapper.toResponse(contract, settlementDate, 0, BigDecimal.ZERO.setScale(2), true, 0L);
        }

        // 5. Determine if early settlement (before due date)
        LocalDate dueDate = contract.getDueDate();
        boolean isEarlySettlement = settlementDate.isBefore(dueDate);

        BigDecimal principalAmount = contract.getPrincipalAmount();
        BigDecimal annualInterestRate = contract.getInterestRate();
        BigDecimal interestAmount;
        int depositMonths;

        if (isEarlySettlement) {
            // Early settlement: interestAmount = principal × 0.3% × số ngày gửi
            // Formula: principal * 0.003 * (settlementDate - openDate) in days
            long depositDays = java.time.temporal.ChronoUnit.DAYS.between(openDate, settlementDate);
            depositMonths = Period.between(openDate, settlementDate).getYears() * 12
                    + Period.between(openDate, settlementDate).getMonths();
            BigDecimal earlyRate = new BigDecimal("0.003"); // 0.3%
            interestAmount = principalAmount
                    .multiply(earlyRate)
                    .multiply(BigDecimal.valueOf(depositDays));
        } else {
            // Normal settlement (on or after due date): principal × (rate/12) × months
            depositMonths = Period.between(openDate, settlementDate).getYears() * 12
                    + Period.between(openDate, settlementDate).getMonths();
            BigDecimal monthlyRate = annualInterestRate.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
            interestAmount = principalAmount
                    .multiply(monthlyRate)
                    .multiply(BigDecimal.valueOf(depositMonths));
        }

        // 5. Round interestAmount to 2 decimal places
        interestAmount = interestAmount.setScale(2, RoundingMode.HALF_UP);

        // 6. Return response using mapper
        long totalDepositDays = java.time.temporal.ChronoUnit.DAYS.between(openDate, settlementDate);
        return InterestCalculationMapper.toResponse(contract, settlementDate, depositMonths, interestAmount, isEarlySettlement, totalDepositDays);
    }
}
