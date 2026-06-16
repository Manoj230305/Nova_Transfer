package com.example.moneytransfer.exception;

public class IdempotencyKeyViolationException extends RuntimeException {

    public IdempotencyKeyViolationException(String message) {
        super(message);
    }
}
