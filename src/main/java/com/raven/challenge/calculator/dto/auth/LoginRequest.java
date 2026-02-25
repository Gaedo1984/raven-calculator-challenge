package com.raven.challenge.calculator.dto.auth;

public record LoginRequest(
        String username,
        String password
) {}
