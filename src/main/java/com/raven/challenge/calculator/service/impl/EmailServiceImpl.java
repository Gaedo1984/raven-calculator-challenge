package com.raven.challenge.calculator.service.impl;

import com.raven.challenge.calculator.client.MailboxLayerClient;
import com.raven.challenge.calculator.service.EmailService;
import com.raven.challenge.calculator.exception.EmailValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final MailboxLayerClient mailboxLayerClient;

    @Value("${external.api.mailboxlayer.key}")
    private String apiKey;

    @Override
    public void validateEmailOrThrow(String email) {
        var response = mailboxLayerClient.validateEmail(apiKey, email);

        if (response == null) {
            throw new EmailValidationException("Could not verify email with provider");
        }

        if (!response.formatValid()) {
            throw new EmailValidationException("Invalid email format");
        }

        if (response.disposable()) {
            throw new EmailValidationException("Disposable email addresses are not allowed");
        }
        if (!response.mxFound()) {
            throw new EmailValidationException("No valid MX records found for this domain");
        }
    }
}
