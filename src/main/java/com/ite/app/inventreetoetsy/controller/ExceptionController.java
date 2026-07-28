package com.ite.app.inventreetoetsy.controller;

import java.time.LocalDateTime;

import com.ite.app.inventreetoetsy.exception.EtsyAuthenticationRequiredException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.ite.app.inventreetoetsy.dto.ErrorResponse;
import com.ite.app.inventreetoetsy.exception.InvalidWebHookException;

@ControllerAdvice
public class ExceptionController {

    @ExceptionHandler(InvalidWebHookException.class)
    public ResponseEntity<ApiError> handleInvalidWebHookException(InvalidWebHookException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("WEBHOOK_ERROR", exception.getMessage()));
    }
    @ExceptionHandler(EtsyAuthenticationRequiredException.class)
    public ResponseEntity<ApiError> handle(EtsyAuthenticationRequiredException ex) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(
                        "ETSY_AUTH_REQUIRED",
                        "The Etsy authorization has expired. Please authenticate again."
                ));
    }


}
