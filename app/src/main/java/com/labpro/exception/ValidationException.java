package com.labpro.exception;
// In ValidationException.java
public class ValidationException extends LogisticsException {

    private static final String ERROR_CODE = "VALIDATION_ERROR";

    public ValidationException(String message) {
        super(message); // Call the NEW LogisticsException(String userMessage) constructor
        this.errorCode = ERROR_CODE;
        // this.userMessage = message; // Already set by super(message) if LogisticsException sets it.
                                     // Or, if LogisticsException's constructor is (String errorCode, String message),
                                     // then this.userMessage = message is correct here, and LogisticsException should
                                     // ensure its super(message) is called.
    }
}