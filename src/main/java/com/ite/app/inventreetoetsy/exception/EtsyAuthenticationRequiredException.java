package com.ite.app.inventreetoetsy.exception;

public class EtsyAuthenticationRequiredException extends RuntimeException {

    public EtsyAuthenticationRequiredException(String message) {
        super(message);
    }

}