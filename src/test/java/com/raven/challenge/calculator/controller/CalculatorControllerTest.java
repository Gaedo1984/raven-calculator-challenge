package com.raven.challenge.calculator.controller;

import com.raven.challenge.calculator.dto.operation.OperationRequest;
import com.raven.challenge.calculator.dto.operation.OperationResponse;
import com.raven.challenge.calculator.service.CalculatorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculatorControllerTest {

    @Mock
    private CalculatorService calculatorService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CalculatorController calculatorController;

    @Test
    void calculate_ShouldReturnOperationResponse() {
        // Given
        String username = "testuser";
        OperationRequest request = new OperationRequest("ADDITION", BigDecimal.TEN, BigDecimal.ONE);
        OperationResponse expectedResponse = new OperationResponse(
                UUID.randomUUID(), "ADDITION", BigDecimal.TEN, BigDecimal.ONE, BigDecimal.valueOf(11), "timestamp", "userId"
        );

        when(authentication.getName()).thenReturn(username);
        when(calculatorService.calculate(eq(request), eq(username))).thenReturn(expectedResponse);

        // When
        ResponseEntity<OperationResponse> response = calculatorController.calculate(request, authentication);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(calculatorService).calculate(eq(request), eq(username));
    }
}
