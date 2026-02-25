package com.raven.challenge.calculator.service.impl;

import com.raven.challenge.calculator.client.MailboxLayerClient;
import com.raven.challenge.calculator.dto.client.MailboxLayerResponse;
import com.raven.challenge.calculator.exception.EmailValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    private MailboxLayerClient mailboxLayerClient;

    @InjectMocks
    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "apiKey", "test-api-key");
    }

    @Test
    void validateEmailOrThrow_ShouldSucceed_WhenEmailIsValid() {
        // Given
        String email = "test@example.com";
        MailboxLayerResponse response = new MailboxLayerResponse(email, true, true, false, 0.8);

        when(mailboxLayerClient.validateEmail(anyString(), eq(email))).thenReturn(response);

        // When & Then
        assertDoesNotThrow(() -> emailService.validateEmailOrThrow(email));
        verify(mailboxLayerClient).validateEmail(anyString(), eq(email));
    }

    @Test
    void validateEmailOrThrow_ShouldThrowException_WhenResponseIsNull() {
        // Given
        String email = "test@example.com";

        when(mailboxLayerClient.validateEmail(anyString(), eq(email))).thenReturn(null);

        // When & Then
        EmailValidationException exception = assertThrows(EmailValidationException.class, () -> 
            emailService.validateEmailOrThrow(email)
        );
        assertEquals("Could not verify email with provider", exception.getMessage());
    }

    @Test
    void validateEmailOrThrow_ShouldThrowException_WhenFormatIsInvalid() {
        // Given
        String email = "invalid-email";
        MailboxLayerResponse response = new MailboxLayerResponse(email, false, true, false, 0.0);

        when(mailboxLayerClient.validateEmail(anyString(), eq(email))).thenReturn(response);

        // When & Then
        EmailValidationException exception = assertThrows(EmailValidationException.class, () -> 
            emailService.validateEmailOrThrow(email)
        );
        assertEquals("Invalid email format", exception.getMessage());
    }

    @Test
    void validateEmailOrThrow_ShouldThrowException_WhenEmailIsDisposable() {
        // Given
        String email = "disposable@example.com";
        MailboxLayerResponse response = new MailboxLayerResponse(email, true, true, true, 0.5);

        when(mailboxLayerClient.validateEmail(anyString(), eq(email))).thenReturn(response);

        // When & Then
        EmailValidationException exception = assertThrows(EmailValidationException.class, () -> 
            emailService.validateEmailOrThrow(email)
        );
        assertEquals("Disposable email addresses are not allowed", exception.getMessage());
    }

    @Test
    void validateEmailOrThrow_ShouldThrowException_WhenMxRecordsNotFound() {
        // Given
        String email = "no-mx@example.com";
        MailboxLayerResponse response = new MailboxLayerResponse(email, true, false, false, 0.5);

        when(mailboxLayerClient.validateEmail(anyString(), eq(email))).thenReturn(response);

        // When & Then
        EmailValidationException exception = assertThrows(EmailValidationException.class, () -> 
            emailService.validateEmailOrThrow(email)
        );
        assertEquals("No valid MX records found for this domain", exception.getMessage());
    }
}
