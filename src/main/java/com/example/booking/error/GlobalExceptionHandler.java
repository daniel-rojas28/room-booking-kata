package com.example.booking.error;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApi(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(new ApiError(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,          // @Valid failed (blank title, bad email, attendees < 1)
            HttpMessageNotReadableException.class,          // bad JSON, or "start": "not-a-date"
            MissingServletRequestParameterException.class,  // ?start= missing on /rooms/available
            MethodArgumentTypeMismatchException.class,      // ?attendees=abc
            MissingRequestHeaderException.class             // no X-User-Email on cancel
    })
    public ResponseEntity<ApiError> handleBadInput(Exception e) {
        return ResponseEntity.badRequest().body(new ApiError("VALIDATION_ERROR", e.getMessage()));
    }
}
