package com.raven.challenge.calculator.service;

import com.raven.challenge.calculator.dto.operation.OperationRequest;
import com.raven.challenge.calculator.dto.operation.OperationResponse;

public interface CalculatorService {
    OperationResponse calculate(OperationRequest request, String username);
}
