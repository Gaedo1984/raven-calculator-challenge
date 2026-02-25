package com.raven.challenge.calculator.dto.error;

import java.util.List;

public record ErrorResponse(
        int status,
        String message,
        List<String> details
) {}
