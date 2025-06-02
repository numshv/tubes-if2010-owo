package com.labpro.exception;

public class ValidationException extends LogisticsException {

    private static final String ERROR_CODE = "VALIDATION_ERROR";

    public ValidationException(String message) {
        super();
        this.errorCode = ERROR_CODE;
        this.userMessage = message;
    }
}