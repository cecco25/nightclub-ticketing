package com.ceccopause.nightclub.web.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        List<String> fieldErrors) {

    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, LocalDateTime.now(), List.of());
    }

    public ErrorResponse(int status, String error, String message, List<String> fieldErrors) {
        this(status, error, message, LocalDateTime.now(), fieldErrors);
    }
}
