package com.assessment.user.exception;

import com.assessment.user.response.CommonResponse;
import com.assessment.user.enumaration.ResponseStatus;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<CommonResponse> customExceptionHandler(CustomException cex, HttpServletRequest request) {
        log.error("Custom Exception: {} {} Exception Message: {}", request.getMethod(), request.getRequestURI(), cex.getMessage());
        return build(cex.getHttpStatus(), cex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResponse> validationHandler(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
        log.error("Validation failed: {} {} Fields: {}", request.getMethod(), request.getRequestURI(), fields);
        return build(HttpStatus.BAD_REQUEST, "Validation failed", fields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<CommonResponse> unreadableBodyHandler(HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.error("Unreadable body: {} {}", request.getMethod(), request.getRequestURI());
        return build(HttpStatus.BAD_REQUEST, "Request body is missing or is not valid JSON", null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<CommonResponse> methodNotAllowedHandler(HttpRequestMethodNotSupportedException ex) {
        return build(HttpStatus.METHOD_NOT_ALLOWED,
                "Method " + ex.getMethod() + " is not supported for this endpoint", null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<CommonResponse> notFoundHandler(NoResourceFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "Endpoint not found", null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<CommonResponse> dataIntegrityHandler(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.error("Data integrity violation: {} {} Cause: {}",
                request.getMethod(), request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "The data conflicts with an existing record", null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<CommonResponse> authenticationHandler(AuthenticationException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Authentication is required", null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<CommonResponse> accessDeniedHandler(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, "You do not have permission to do this", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse> exceptionHandler(Exception ex, HttpServletRequest request) {
        log.error("Exception: {} {} Exception Message: {}",
                request.getMethod(), request.getRequestURI(), ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Please try again", null);
    }

    private ResponseEntity<CommonResponse> build(HttpStatus httpStatus, String message, Object data) {
        CommonResponse response = new CommonResponse();
        response.setStatusCode(httpStatus.value());
        response.setStatus(ResponseStatus.FAILURE);
        response.setMessage(message);
        response.setData(data);
        return ResponseEntity.status(httpStatus).body(response);
    }
}