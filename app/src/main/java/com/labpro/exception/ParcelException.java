package com.labpro.exception;

public class ParcelException extends LogisticsException {

    private static final String DEFAULT_ERROR_CODE = "PARCEL_ERROR";

    public ParcelException(String message) {
		this.errorCode = DEFAULT_ERROR_CODE;
		this.userMessage = message;
    }

    public ParcelException(String message, Throwable cause) {
		super(DEFAULT_ERROR_CODE, message, cause);
	}
}
