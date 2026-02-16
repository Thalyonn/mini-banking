package com.htd.banking.exception;

public class InvalidSenderReceiverException extends RuntimeException {
    public InvalidSenderReceiverException(String message) {
        super(message);
    }
}
