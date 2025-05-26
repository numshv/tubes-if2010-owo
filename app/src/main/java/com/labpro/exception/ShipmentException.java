package com.labpro.exception;

public class ShipmentException extends LogisticsException {
    
	private static final String DEFAULT_ERROR_CODE = "SHIPMENT_ERROR";

    public ShipmentException(String message) {
		this.errorCode = DEFAULT_ERROR_CODE;
		this.userMessage = message;
	}

    public ShipmentException(String message, Throwable cause) {
        super(DEFAULT_ERROR_CODE, message, cause);
    }

    public ShipmentException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
