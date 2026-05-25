package com.microcredit.creditapprovalengine.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({EntityNotFoundException.class, ApplicationNotFoundException.class})
    public ResponseEntity<com.microcredit.creditapprovalengine.dto.ErrorResponse> handleNotFound(RuntimeException ex) {
        com.microcredit.creditapprovalengine.dto.ErrorResponse err = new com.microcredit.creditapprovalengine.dto.ErrorResponse("Not Found", ex.getMessage(), LocalDateTime.now());
        return new ResponseEntity<>(err, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({IllegalArgumentException.class, InvalidApplicationException.class})
    public ResponseEntity<com.microcredit.creditapprovalengine.dto.ErrorResponse> handleBadRequest(RuntimeException ex) {
        com.microcredit.creditapprovalengine.dto.ErrorResponse err = new com.microcredit.creditapprovalengine.dto.ErrorResponse("Bad Request", ex.getMessage(), LocalDateTime.now());
        return new ResponseEntity<>(err, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<com.microcredit.creditapprovalengine.dto.ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        com.microcredit.creditapprovalengine.dto.ErrorResponse err = new com.microcredit.creditapprovalengine.dto.ErrorResponse("Bad Request", message, LocalDateTime.now());
        return new ResponseEntity<>(err, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<com.microcredit.creditapprovalengine.dto.ErrorResponse> handleGeneric(Exception ex) {
        com.microcredit.creditapprovalengine.dto.ErrorResponse err = new com.microcredit.creditapprovalengine.dto.ErrorResponse("Internal Server Error", "Something went wrong", LocalDateTime.now());
        return new ResponseEntity<>(err, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

