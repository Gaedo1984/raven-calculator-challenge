package com.raven.challenge.calculator.service.impl;

import com.raven.challenge.calculator.dto.auth.LoginRequest;
import com.raven.challenge.calculator.dto.auth.RegisterRequest;
import com.raven.challenge.calculator.dto.auth.UserResponse;
import com.raven.challenge.calculator.exception.InvalidCredentialsException;
import com.raven.challenge.calculator.mapper.UserMapper;
import com.raven.challenge.calculator.entity.User;
import com.raven.challenge.calculator.repository.UserRepository;
import com.raven.challenge.calculator.security.JwtUtils;
import com.raven.challenge.calculator.service.AuthService;
import com.raven.challenge.calculator.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtUtils jwtUtils;
    private final UserMapper userMapper;

    @Override
    public UserResponse register(RegisterRequest request) {
        // Validación de existencia de usuario
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        emailService.validateEmailOrThrow(request.email());

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Override
    public String login(LoginRequest login) {
        User user = userRepository.findByUsername(login.username())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(login.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Credenciales inválidas");
        }
        return jwtUtils.generateToken(user.getUsername());
    }
}
