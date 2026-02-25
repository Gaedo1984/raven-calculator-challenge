package com.raven.challenge.calculator.mapper;

import com.raven.challenge.calculator.dto.operation.OperationRequest;
import com.raven.challenge.calculator.dto.operation.OperationResponse;
import com.raven.challenge.calculator.entity.Operation;
import com.raven.challenge.calculator.entity.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class OperationMapper {

    public Operation toEntity(OperationRequest request, User user, BigDecimal result) {
        if (request == null) return null;

        Operation op = new Operation();
        op.setUser(user);
        op.setOperation(request.operation().toUpperCase());
        op.setOperandA(request.operandA().doubleValue());

        op.setOperandB(request.operandB() != null ? request.operandB().doubleValue() : 0);
        op.setResult(result.doubleValue());

        return op;
    }

    public OperationResponse toResponse(Operation op) {
        if (op == null) return null;

        return new OperationResponse(
                op.getId(),
                op.getOperation(),
                BigDecimal.valueOf(op.getOperandA()),
                BigDecimal.valueOf(op.getOperandB()),
                BigDecimal.valueOf(op.getResult()),
                op.getTimestamp().toString(),
                op.getUser().getId().toString()
        );
    }
}
