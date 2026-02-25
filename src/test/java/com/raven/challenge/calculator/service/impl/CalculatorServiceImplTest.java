package com.raven.challenge.calculator.service.impl;

import com.raven.challenge.calculator.dto.operation.OperationRequest;
import com.raven.challenge.calculator.dto.operation.OperationResponse;
import com.raven.challenge.calculator.entity.Operation;
import com.raven.challenge.calculator.entity.User;
import com.raven.challenge.calculator.mapper.OperationMapper;
import com.raven.challenge.calculator.repository.OperationRepository;
import com.raven.challenge.calculator.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculatorServiceImplTest {

    @Mock
    private OperationRepository operationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OperationMapper operationMapper;

    @InjectMocks
    private CalculatorServiceImpl calculatorService;

    @Test
    void calculate_ShouldReturnResponse_WhenValidRequest() {
        // Given
        String username = "testuser";
        OperationRequest request = new OperationRequest("ADDITION", BigDecimal.TEN, BigDecimal.ONE);
        User user = new User();
        user.setUsername(username);
        
        Operation operation = new Operation();
        OperationResponse expectedResponse = new OperationResponse(UUID.randomUUID(), "ADDITION", BigDecimal.TEN, BigDecimal.ONE, BigDecimal.valueOf(11), "timestamp", "userId");

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(operationMapper.toEntity(any(), any(), any())).thenReturn(operation);
        when(operationRepository.save(any())).thenReturn(operation);
        when(operationMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        OperationResponse response = calculatorService.calculate(request, username);

        // Then
        assertNotNull(response);
        assertEquals(expectedResponse, response);
        verify(userRepository).findByUsername(username);
        verify(operationRepository).save(operation);
    }

    @Test
    void calculate_ShouldThrowException_WhenUserNotFound() {
        // Given
        String username = "unknown";
        OperationRequest request = new OperationRequest("ADDITION", BigDecimal.TEN, BigDecimal.ONE);

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            calculatorService.calculate(request, username)
        );
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void calculate_ShouldThrowException_WhenOperandOutOfRange() {
        // Given
        String username = "testuser";
        OperationRequest request = new OperationRequest("ADDITION", new BigDecimal("1000001"), BigDecimal.ONE);
        User user = new User();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            calculatorService.calculate(request, username)
        );
        assertEquals("Operand out of range (-1,000,000 to 1,000,000)", exception.getMessage());
    }
    
    @Test
    void calculate_ShouldThrowException_WhenDivisionByZero() {
        // Given
        String username = "testuser";
        OperationRequest request = new OperationRequest("DIVISION", BigDecimal.TEN, BigDecimal.ZERO);
        User user = new User();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When & Then
        ArithmeticException exception = assertThrows(ArithmeticException.class, () -> 
            calculatorService.calculate(request, username)
        );
        assertEquals("Division by zero is not allowed", exception.getMessage());
    }

    @Test
    void calculate_ShouldThrowException_WhenSquareRootOfNegative() {
        // Given
        String username = "testuser";
        OperationRequest request = new OperationRequest("SQUARE_ROOT", new BigDecimal("-9"), null);
        User user = new User();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When & Then
        ArithmeticException exception = assertThrows(ArithmeticException.class, () -> 
            calculatorService.calculate(request, username)
        );
        assertEquals("Square root of negative numbers is not allowed", exception.getMessage());
    }

    @Test
    void calculate_ShouldThrowException_WhenInvalidOperation() {
        // Given
        String username = "testuser";
        OperationRequest request = new OperationRequest("INVALID_OP", BigDecimal.TEN, BigDecimal.ONE);
        User user = new User();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> 
            calculatorService.calculate(request, username)
        );
    }
}
