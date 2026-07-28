package com.ite.app.inventreetoetsy.exception;

public class AuthenticationCallbackException extends RuntimeException{

    String errorType;
    String errorUri;

    public AuthenticationCallbackException(String message, String errorType, String errorUri) {
        super(message);
        this.errorType = errorType;
        this.errorUri = errorUri;
    }

    public AuthenticationCallbackException() {
    }

    public AuthenticationCallbackException(String message) {
        super(message);
    }

    public AuthenticationCallbackException(Throwable cause) {
        super(cause);
    }

    public AuthenticationCallbackException(String message, Throwable cause) {
        super(message, cause);
    }

    public AuthenticationCallbackException(String message, Throwable cause, boolean enableSuppression,
                                           boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    
    
}
