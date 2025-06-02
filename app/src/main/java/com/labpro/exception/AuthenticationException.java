package com.labpro.exception;

public class AuthenticationException extends LogisticsException {

    private static final String ERROR_CODE = "AUTHENTICATION_ERROR";

    public AuthenticationException(String message) {
        super();
        this.errorCode = ERROR_CODE;
        this.userMessage = message;
    }
}