package com.digitalgoldvault.Controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice(assignableTypes = MasterTableController.class)
public class MasterTableErrors {

    /* ==========================================================
       1. HTTP RESPONSE STATUS EXCEPTION HANDLER
       ========================================================== */

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> status(
            ResponseStatusException e
    ) {

        return ResponseEntity
                .status(e.getStatusCode())
                .body(Map.of(
                        "message",
                        e.getReason() == null
                                ? "Request failed"
                                : e.getReason()
                ));
    }


    /* ==========================================================
       2. FORM VALIDATION EXCEPTION HANDLER
       ========================================================== */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validation(
            MethodArgumentNotValidException e
    ) {

        // Collect all field validation error messages

        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining("; "));


        // Return the validation error response

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message",
                        message.isBlank() ? "Invalid input" : message
                ));
    }


    /* ==========================================================
       3. DATABASE CONSTRAINT EXCEPTION HANDLER
       ========================================================== */

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> constraint(
            DataIntegrityViolationException e
    ) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "message",
                        "Record conflicts with a database constraint. " +
                                "Check unique values and linked records."
                ));
    }

}