package com.raven.challenge.calculator.constant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BinaryOperator;

public enum OperationType {
    ADDITION(BigDecimal::add),
    SUBTRACTION(BigDecimal::subtract),
    MULTIPLICATION(BigDecimal::multiply),
    DIVISION((a, b) -> {
        if (b.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("Division by zero is not allowed");
        }
        return a.divide(b, 2, RoundingMode.HALF_UP);
    }),
    SQUARE_ROOT((a, b) -> {
        if (a.compareTo(BigDecimal.ZERO) < 0) {
            throw new ArithmeticException("Square root of negative numbers is not allowed");
        }
        return BigDecimal.valueOf(Math.sqrt(a.doubleValue())).setScale(2, RoundingMode.HALF_UP);
    });

    private final BinaryOperator<BigDecimal> operator;

    OperationType(BinaryOperator<BigDecimal> operator) {
        this.operator = operator;
    }

    public BigDecimal apply(BigDecimal a, BigDecimal b) {
        return operator.apply(a, b);
    }
}
