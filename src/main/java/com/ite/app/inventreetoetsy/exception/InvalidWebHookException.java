package com.ite.app.inventreetoetsy.exception;

public class InvalidWebHookException extends RuntimeException{

    public InvalidWebHookException() {
    }

    public InvalidWebHookException(String message) {
        super(message);
    }

    public InvalidWebHookException(Throwable cause) {
        super(cause);
    }

    public InvalidWebHookException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidWebHookException(String message, Throwable cause, boolean enableSuppression,
            boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    
    
}
