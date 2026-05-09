package com.czy.lab_system.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException e) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        e.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.put(error.getField(), error.getDefaultMessage()));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation failed");
        response.put("fields", fieldErrors);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        if ("Device not found".equals(e.getMessage())) {
            status = HttpStatus.NOT_FOUND;
        } else if ("User not found".equals(e.getMessage())) {
            status = HttpStatus.NOT_FOUND;
        } else if ("Invalid username or password".equals(e.getMessage())) {
            status = HttpStatus.UNAUTHORIZED;
        } else if ("Current password is incorrect".equals(e.getMessage())) {
            status = HttpStatus.BAD_REQUEST;
        } else if ("New password and confirm password do not match".equals(e.getMessage())) {
            status = HttpStatus.BAD_REQUEST;
        } else if ("Public registration cannot create admin accounts".equals(e.getMessage())) {
            status = HttpStatus.BAD_REQUEST;
        } else if ("Asset number already exists".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Device already has an active borrow record".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Device is not available for borrowing".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Username already exists".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Email already exists".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Experiment not found".equals(e.getMessage())) {
            status = HttpStatus.NOT_FOUND;
        } else if ("Experiment booking not found".equals(e.getMessage())) {
            status = HttpStatus.NOT_FOUND;
        } else if ("Experiment is disabled".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Only teachers can book experiments".equals(e.getMessage())) {
            status = HttpStatus.FORBIDDEN;
        } else if ("Experiment booking time is invalid".equals(e.getMessage())) {
            status = HttpStatus.BAD_REQUEST;
        } else if ("Requested time is outside the allowed booking slots".equals(e.getMessage())) {
            status = HttpStatus.BAD_REQUEST;
        } else if ("Experiment has no device requirements".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Insufficient device availability".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Experiment booking is not pending approval".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Experiment booking cannot be cancelled".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Experiment booking cannot be rejected".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Experiment booking cannot be completed".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        } else if ("Experiment code already exists".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT;
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status.value());
        response.put("error", e.getMessage());

        return new ResponseEntity<>(response, status);
    }
}
