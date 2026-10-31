package com.databridge.api;

import java.time.Instant;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Problem> validation(MethodArgumentNotValidException ex) {
        var errors = new LinkedHashMap<String,String>(); ex.getBindingResult().getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new Problem("VALIDATION_ERROR", "Invalid request", errors, Instant.now()));
    }
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Problem> status(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(new Problem("REQUEST_ERROR", ex.getReason(), Map.of(), Instant.now()));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Problem> illegal(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new Problem("INVALID_OPERATION", ex.getMessage(), Map.of(), Instant.now()));
    }
    public record Problem(String code, String message, Map<String,String> fields, Instant timestamp) {}
}

