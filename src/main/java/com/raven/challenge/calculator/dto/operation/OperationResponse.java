package com.raven.challenge.calculator.dto.operation;

import java.math.BigDecimal;
import java.util.UUID;

public record OperationResponse(
        UUID id,
        String operation,
        BigDecimal operandA,
        BigDecimal operandB,
        BigDecimal result,
        String timestamp,
        String userId
) {}