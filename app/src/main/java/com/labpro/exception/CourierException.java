package com.labpro.exception;

public class CourierException extends LogisticsException {
    private static final String DEFAULT_ERROR_CODE = "COURIER_ERROR";

    public CourierException(String message) {
        super(message); // <-- TAMBAHKAN BARIS INI
        this.errorCode = DEFAULT_ERROR_CODE;
        this.userMessage = message;
    }

    public CourierException(String message, Throwable cause) {
        super(DEFAULT_ERROR_CODE, message, cause);
    }

    public CourierException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
