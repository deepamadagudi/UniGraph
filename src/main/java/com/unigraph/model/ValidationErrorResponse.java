package com.unigraph.model;

import java.time.LocalDateTime;
import java.util.Map;

public class ValidationErrorResponse {

    private int                 status;
    private String              message;
    private Map<String, String> errors;    // ← field → error message
    private LocalDateTime       timestamp;

    public ValidationErrorResponse(int status, String message,
                                   Map<String, String> errors) {
        this.status    = status;
        this.message   = message;
        this.errors    = errors;
        this.timestamp = LocalDateTime.now();
    }

    public int                 getStatus()    { return status; }
    public String              getMessage()   { return message; }
    public Map<String, String> getErrors()    { return errors; }
    public LocalDateTime       getTimestamp() { return timestamp; }
}