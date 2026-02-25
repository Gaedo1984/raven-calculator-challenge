package com.raven.challenge.calculator.controller;

import com.raven.challenge.calculator.dto.auth.AuthResponse;
import com.raven.challenge.calculator.dto.auth.LoginRequest;
import com.raven.challenge.calculator.dto.auth.RegisterRequest;
import com.raven.challenge.calculator.dto.auth.UserResponse;
import com.raven.challenge.calculator.repository.UserRepository;
import com.raven.challenge.calculator.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_ShouldReturnSuccessMessage() {
        // Given
        RegisterRequest request = new RegisterRequest("testuser", "password", "test@example.com");
        UserResponse userResponse = new UserResponse(1L, "testuser", "test@example.com", LocalDateTime.now());

        when(authService.register(any(RegisterRequest.class))).thenReturn(userResponse);

        // When
        ResponseEntity<?> response = authController.register(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("User registered successfully", ((Map<?, ?>) response.getBody()).get("message"));
        verify(authService).register(request);
    }

    @Test
    void login_ShouldReturnToken() {
        // Given
        LoginRequest request = new LoginRequest("testuser", "password");
        String token = "jwt-token";

        when(authService.login(any(LoginRequest.class))).thenReturn(token);

        // When
        ResponseEntity<AuthResponse> response = authController.login(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(token, response.getBody().token());
        verify(authService).login(request);
    }
}
