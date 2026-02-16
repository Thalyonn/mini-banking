package com.htd.banking.exceptioncontroller;


import com.htd.banking.exception.*;
import org.hibernate.PropertyValueException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private MessageSource messageSource;

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> handleIllegalArgument(IllegalArgumentException ex, Locale locale) {
        return new ResponseEntity<>(Map.of("error", messageSource.getMessage("illegalArgument", null, locale)), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AccountAlreadyExistsException.class)
    public ResponseEntity<Map<String,String>> handleAccountAlreadyExists(AccountAlreadyExistsException ex, Locale locale) {
        return new ResponseEntity<>(Map.of("error", messageSource.getMessage("account.alreadyExists", null, locale)), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AccountNotFound.class)
    public ResponseEntity<Map<String,String>> handleAccountNotFound(AccountNotFound ex, Locale locale) {
        return new ResponseEntity<>(Map.of("error", messageSource.getMessage("account.notFound", null, locale)), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleUserNotFound(UserNotFoundException ex, Locale locale) {
        return new ResponseEntity<>(Map.of("error", messageSource.getMessage("userNotFound", null, locale)), HttpStatus.NOT_FOUND);
    }

    /**
     *
     * @param ex {@link org.springframework.web.client.HttpClientErrorException.BadRequest}
     * @return {@link ResponseEntity} of a {@link Map} of {@link String} key-values
     * <br><br>
     * Generic Bad Request handler
     */
    @ExceptionHandler(HttpClientErrorException.BadRequest.class)
    public ResponseEntity<Map<String,String>> handleGenericBadRequest(HttpClientErrorException.BadRequest ex, Locale locale) {
        return new ResponseEntity<>(Map.of("error", messageSource.getMessage("badRequest", null, locale)), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<Map<String,String>> handleInsufficientBalance(InsufficientBalanceException ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NegativeAmountException.class)
    public ResponseEntity<Map<String,String>> handleNegativeAmount(NegativeAmountException ex, Locale locale) {
        return new ResponseEntity<>(Map.of("error", messageSource.getMessage("negativeAmount", null, locale)), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<Map<String,String>> handleUnauthorizedAccess(UnauthorizedAccessException ex, Locale locale) {
        return new ResponseEntity<>(Map.of("error", messageSource.getMessage("unauthorizedAccess", null, locale)), HttpStatus.UNAUTHORIZED);
    }

    /**
     *
     * @param ex {@link DataIntegrityViolationException}
     * @return {@link ResponseEntity} of a {@link Map} of {@link String} key-values
     * <br><br>
     * Exists for future proofing (deletion of accounts or direct user input CRUD)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrityViolation(DataIntegrityViolationException ex, Locale locale) {
        Map<String, String> error = new HashMap<>();
        String err = "";
        Throwable cause = ex.getRootCause();
        if (cause instanceof PropertyValueException propertyValueException) {
            err = messageSource.getMessage("propertyValueEX", null, locale) + " " + propertyValueException.getPropertyName(); // Nullable exception
        }
        else if (cause instanceof ConstraintViolationException constraintViolationException) {
            String constraintName = constraintViolationException.getConstraintName();

            if (constraintName != null) {
                if (constraintName.contains("uk") || constraintName.contains("unique")) {
                    err = messageSource.getMessage("duplicateEntry", null, locale);
                } else if (constraintName.contains("fk")) {
                    err = messageSource.getMessage("foreignKeyEX", null, locale);
                }
            }
        }
        error.put("error", err);
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
    @ExceptionHandler (InvalidSenderReceiverException.class)
    public ResponseEntity<Map<String,String>> handeInvalidSenderReceiver(InvalidSenderReceiverException ex, Locale locale){
        return new ResponseEntity<>(Map.of("error", messageSource.getMessage("invalidSenderReceiver", null, locale)), HttpStatus.BAD_REQUEST);
    }
}