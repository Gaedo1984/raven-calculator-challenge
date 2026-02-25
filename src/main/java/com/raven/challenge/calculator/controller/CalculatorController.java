package com.raven.challenge.calculator.controller;

import com.raven.challenge.calculator.dto.operation.OperationRequest;
import com.raven.challenge.calculator.dto.operation.OperationResponse;
import com.raven.challenge.calculator.service.CalculatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calculate")
@RequiredArgsConstructor
@Tag(name = "Calculadora", description = "Operaciones matemáticas con precisión decimal")
@SecurityRequirement(name = "Bearer Authentication") // Indica que requiere JWT
public class CalculatorController {

    private final CalculatorService calculatorService;

    @Operation(summary = "Realizar cálculo", description = "Soporta ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION, SQUARE_ROOT")
    @ApiResponse(responseCode = "200", description = "Cálculo realizado y guardado")
    @ApiResponse(responseCode = "400", description = "Error matemático o parámetros fuera de rango")
    @PostMapping
    public ResponseEntity<OperationResponse> calculate(
            @RequestBody OperationRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(calculatorService.calculate(request, authentication.getName()));
    }
}
