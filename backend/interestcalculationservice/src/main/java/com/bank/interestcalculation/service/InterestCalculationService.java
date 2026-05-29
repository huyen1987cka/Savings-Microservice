package com.bank.interestcalculation.service;

import com.bank.interestcalculation.dto.request.InterestCalculationRequest;
import com.bank.interestcalculation.dto.response.InterestCalculationResponse;

public interface InterestCalculationService {

    InterestCalculationResponse calculate(InterestCalculationRequest request);
}
