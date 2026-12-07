package com.nilachakra.data.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // Custom structure for error response
    private ResponseEntity<Map<String, Object>> buildErrorResponse(String message, HttpStatus status, Exception ex) {
        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("timestamp", LocalDateTime.now());
        errorBody.put("status", status.value());
        errorBody.put("error", status.getReasonPhrase());
        errorBody.put("message", message);

        // Log the exception with stack trace
        log.error("Exception occurred: {}", message, ex);

        return new ResponseEntity<>(errorBody, status);
    }

    // Handle resource not found
    @ExceptionHandler(EmptyResultDataAccessException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(EmptyResultDataAccessException ex) {
        return buildErrorResponse("Resource not found", HttpStatus.NOT_FOUND, ex);
    }

    // Handle invalid arguments in path or query params
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String msg = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";
        return buildErrorResponse(msg, HttpStatus.BAD_REQUEST, ex);
    }

    // Handle missing required request parameters
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParams(MissingServletRequestParameterException ex) {
        String msg = "Missing required parameter: " + ex.getParameterName();
        return buildErrorResponse(msg, HttpStatus.BAD_REQUEST, ex);
    }

    // Handle all other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(Exception ex) {
        return buildErrorResponse("Internal Server Error: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, ex);
    }

    @ExceptionHandler(DuplicateFieldException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateFieldException(DuplicateFieldException ex) {
        return buildErrorResponse(ex.getMessage(), HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(ElementNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleElementNotFoundException(ElementNotFoundException ex) {
        return buildErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND, ex);
    }
}
