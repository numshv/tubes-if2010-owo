package com.labpro.exception;
// In LogisticsException.java

public abstract class LogisticsException extends Exception {
    protected String errorCode;
    protected String userMessage;

	public LogisticsException() {
        super(); // Default Exception constructor, detailMessage will be null
	}

    // NEW or MODIFY constructor to ensure userMessage is also passed as detailMessage
    public LogisticsException(String userMessage) {
        super(userMessage); // Set the detailMessage for getMessage()
        this.userMessage = userMessage;
    }

    public LogisticsException(String errorCode, String message, Throwable cause) {
        super(message, cause); // 'message' here becomes detailMessage
        this.errorCode = errorCode;
        this.userMessage = message;
    }
	
    public String getErrorCode() {
        return this.errorCode;
    }

    public String getUserMessage() {
        // This method is fine, but the issue is what Exception.getMessage() returns.
        return this.userMessage;
    }
}