package com.labpro.exception;

public abstract class LogisticsException extends Exception {
    protected String errorCode;
    protected String userMessage;

	public LogisticsException() {
	}

    public LogisticsException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.userMessage = message;
    }
	
    public String getErrorCode() {
        return this.errorCode;
    }

    public String getUserMessage() {
        return this.userMessage;
    }
}
