package com.ceccopause.nightclub.web.exception;

// Thrown when validatePurchase() is called on ticket already validated.
// Maps to HTTP 409 Conflict. Prevents double-entry: user shares QR with friend,
// first scan succeeds (204), second scan gets 409 + "già validato" message.
public class AlreadyValidatedException extends RuntimeException {
    public AlreadyValidatedException(String message) {
        super(message);
    }

    public AlreadyValidatedException(String message, Throwable cause) {
        super(message, cause);
    }
}
