package com.raven.challenge.calculator.dto.operation;

import java.math.BigDecimal;

public record OperationRequest(
        String operation,
        BigDecimal operandA,
        BigDecimal operandB
) {}
