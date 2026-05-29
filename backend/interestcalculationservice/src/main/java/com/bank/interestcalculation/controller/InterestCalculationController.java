package com.bank.interestcalculation.controller;

import com.bank.interestcalculation.dto.request.InterestCalculationRequest;
import com.bank.interestcalculation.dto.response.InterestCalculationResponse;
import com.bank.interestcalculation.service.InterestCalculationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interest-calculations")
@RequiredArgsConstructor
public class InterestCalculationController {

    private final InterestCalculationService interestCalculationService;

    @PostMapping
    public ResponseEntity<InterestCalculationResponse> calculate(
            @Valid @RequestBody InterestCalculationRequest request) {
        InterestCalculationResponse response = interestCalculationService.calculate(request);
        return ResponseEntity.ok(response);
    }
}
