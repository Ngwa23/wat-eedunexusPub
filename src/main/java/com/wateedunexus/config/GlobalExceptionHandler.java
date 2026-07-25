package com.wateedunexus.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Surfaces the deliberate business-error messages controllers raise via
 * ResponseStatusException, while letting any other (unexpected) exception fall through to
 * Spring Boot's default error handling — which is configured to hide internal details
 * (server.error.include-message=never) so bugs don't leak stack traces / exception text.
 *
 * AccessDeniedException/AuthenticationException are handled explicitly (not by the generic
 * catch-all) so @PreAuthorize denials keep returning 401/403 — the frontend (api.js) branches
 * on those exact status codes to clear the session and redirect to login.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return ResponseEntity.status(status).body(Map.of(
                "status", status.value(),
                "message", ex.getReason() != null ? ex.getReason() : status.getReasonPhrase()
        ));
    }

    /** @Valid/@Pattern/@NotBlank etc. failures on a @RequestBody DTO — was previously falling
        through to the generic 500 handler below, hiding a plain "which field, what's wrong"
        message behind "An unexpected error occurred." */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        FieldError fe = ex.getBindingResult().getFieldError();
        String message = fe != null ? (fe.getField() + " " + fe.getDefaultMessage()) : "Invalid request.";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "status", 400,
                "message", message
        ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                "status", 403,
                "message", "You do not have permission to perform this action."
        ));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthentication(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "status", 401,
                "message", "Authentication required."
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", 500,
                "message", "An unexpected error occurred."
        ));
    }
}
