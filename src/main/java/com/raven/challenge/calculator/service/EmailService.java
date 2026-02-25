package com.raven.challenge.calculator.service;

public interface EmailService {
    /*
    *  Validacion del email.
    * */
    void validateEmailOrThrow(String email);
}
