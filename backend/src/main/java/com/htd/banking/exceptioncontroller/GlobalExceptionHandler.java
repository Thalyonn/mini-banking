package com.htd.banking.exceptioncontroller;


import com.htd.banking.exception.*;
import org.hibernate.PropertyValueException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> handleIllegalArgument(IllegalArgumentException ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AccountAlreadyExistsException.class)
    public ResponseEntity<Map<String,String>> handleAccountAlreadyExists(AccountAlreadyExistsException ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AccountNotFound.class)
    public ResponseEntity<Map<String,String>> handleAccountNotFound(AccountNotFound ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleUserNotFound(UserNotFoundException ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.NOT_FOUND);
    }

    /**
     *
     * @param ex {@link org.springframework.web.client.HttpClientErrorException.BadRequest}
     * @return {@link ResponseEntity} of a {@link Map} of {@link String} key-values
     * <br><br>
     * Generic Bad Request handler
     */
    @ExceptionHandler(HttpClientErrorException.BadRequest.class)
    public ResponseEntity<Map<String,String>> handleGenericBadRequest(HttpClientErrorException.BadRequest ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<Map<String,String>> handleInsufficientBalance(InsufficientBalanceException ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NegativeAmountException.class)
    public ResponseEntity<Map<String,String>> handleNegativeAmount(NegativeAmountException ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<Map<String,String>> handleUnauthorizedAccess(UnauthorizedAccessException ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.UNAUTHORIZED);
    }

    /**
     *
     * @param ex {@link DataIntegrityViolationException}
     * @return {@link ResponseEntity} of a {@link Map} of {@link String} key-values
     * <br><br>
     * Exists for future proofing (deletion of accounts or direct user input CRUD)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        Map<String, String> error = new HashMap<>();
        String err = "";
        Throwable cause = ex.getRootCause();
        if (cause instanceof PropertyValueException propertyValueException) {
            err = "Field cannot be null: " + propertyValueException.getPropertyName(); // Nullable exception
        }
        else if (cause instanceof ConstraintViolationException constraintViolationException) {
            String constraintName = constraintViolationException.getConstraintName();

            if (constraintName != null) {
                if (constraintName.contains("uk") || constraintName.contains("unique")) {
                    err = "Duplicate Entry Detected!";
                } else if (constraintName.contains("fk")) {
                    err = "Cannot modify a referenced value!";
                }
            }
        }
        error.put("error", err);
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
    @ExceptionHandler (InvalidSenderReceiverException.class)
    public ResponseEntity<Map<String,String>> handeInvalidSenderReceiver(Exception ex){
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.BAD_REQUEST);

    }
}