package com.raven.challenge.calculator.service.impl;

import com.raven.challenge.calculator.dto.auth.LoginRequest;
import com.raven.challenge.calculator.dto.auth.RegisterRequest;
import com.raven.challenge.calculator.dto.auth.UserResponse;
import com.raven.challenge.calculator.entity.User;
import com.raven.challenge.calculator.exception.InvalidCredentialsException;
import com.raven.challenge.calculator.mapper.UserMapper;
import com.raven.challenge.calculator.repository.UserRepository;
import com.raven.challenge.calculator.security.JwtUtils;
import com.raven.challenge.calculator.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_ShouldReturnUserResponse_WhenValidRequest() {
        // Given
        RegisterRequest request = new RegisterRequest("testuser", "password", "test@example.com");
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        UserResponse expectedResponse = new UserResponse(1L, "testuser", "test@example.com", LocalDateTime.now());

        when(userRepository.findByUsername(request.username())).thenReturn(Optional.empty());
        doNothing().when(emailService).validateEmailOrThrow(request.email());
        when(userMapper.toEntity(request)).thenReturn(user);
        when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(expectedResponse);

        // When
        UserResponse response = authService.register(request);

        // Then
        assertNotNull(response);
        assertEquals(expectedResponse, response);
        verify(userRepository).findByUsername(request.username());
        verify(emailService).validateEmailOrThrow(request.email());
        verify(userRepository).save(user);
    }

    @Test
    void register_ShouldThrowException_WhenUsernameExists() {
        // Given
        RegisterRequest request = new RegisterRequest("testuser", "password", "test@example.com");

        when(userRepository.findByUsername(request.username())).thenReturn(Optional.of(new User()));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            authService.register(request)
        );
        assertEquals("Username already exists", exception.getMessage());
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsAreValid() {
        // Given
        LoginRequest request = new LoginRequest("testuser", "password");
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        String expectedToken = "jwt-token";

        when(userRepository.findByUsername(request.username())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPassword())).thenReturn(true);
        when(jwtUtils.generateToken(user.getUsername())).thenReturn(expectedToken);

        // When
        String token = authService.login(request);

        // Then
        assertNotNull(token);
        assertEquals(expectedToken, token);
        verify(userRepository).findByUsername(request.username());
        verify(jwtUtils).generateToken(user.getUsername());
    }

    @Test
    void login_ShouldThrowException_WhenUserNotFound() {
        // Given
        LoginRequest request = new LoginRequest("unknown", "password");

        when(userRepository.findByUsername(request.username())).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            authService.login(request)
        );
        assertEquals("Usuario no encontrado", exception.getMessage());
    }

    @Test
    void login_ShouldThrowException_WhenPasswordIsInvalid() {
        // Given
        LoginRequest request = new LoginRequest("testuser", "wrongpassword");
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("encodedPassword");

        when(userRepository.findByUsername(request.username())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPassword())).thenReturn(false);

        // When & Then
        InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class, () -> 
            authService.login(request)
        );
        assertEquals("Credenciales inválidas", exception.getMessage());
    }
}
