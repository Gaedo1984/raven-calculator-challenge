package com.raven.challenge.calculator.service.impl;

import com.raven.challenge.calculator.dto.operation.OperationRequest;
import com.raven.challenge.calculator.dto.operation.OperationResponse;
import com.raven.challenge.calculator.mapper.OperationMapper;
import com.raven.challenge.calculator.entity.Operation;
import com.raven.challenge.calculator.constant.OperationType;
import com.raven.challenge.calculator.entity.User;
import com.raven.challenge.calculator.repository.OperationRepository;
import com.raven.challenge.calculator.repository.UserRepository;
import com.raven.challenge.calculator.service.CalculatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CalculatorServiceImpl implements CalculatorService {

    private final OperationRepository operationRepository;
    private final UserRepository userRepository;
    private final OperationMapper operationMapper;

    @Override
    public OperationResponse calculate(OperationRequest request, String username) {
        //Obtener Usuario
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        //Valida rangos
        validateRange(request.operandA());
        if (request.operandB() != null) validateRange(request.operandB());

        // cálculo usando el Enum
        OperationType type = OperationType.valueOf(request.operation().toUpperCase());
        BigDecimal result = type.apply(request.operandA(), request.operandB());

        Operation op = operationMapper.toEntity(request, user, result);

        Operation savedOp = operationRepository.save(op);

        return operationMapper.toResponse(savedOp);
    }

    private void validateRange(BigDecimal value) {
        BigDecimal limit = new BigDecimal("1000000");
        if (value.abs().compareTo(limit) > 0) {
            throw new IllegalArgumentException("Operand out of range (-1,000,000 to 1,000,000)");
        }
    }
}
