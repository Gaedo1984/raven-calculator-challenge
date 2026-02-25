package com.raven.challenge.calculator.service;

import com.raven.challenge.calculator.dto.auth.LoginRequest;
import com.raven.challenge.calculator.dto.auth.RegisterRequest;
import com.raven.challenge.calculator.dto.auth.UserResponse;

public interface AuthService {

    /**
     * Registra un nuevo usuario aplicando validaciones de existencia
     * y validación de email externa.
     */
    UserResponse register(RegisterRequest request);

    /**
     * Autentica al usuario y retorna un Token JWT si las credenciales son válidas.
     */
    String login(LoginRequest request);
}