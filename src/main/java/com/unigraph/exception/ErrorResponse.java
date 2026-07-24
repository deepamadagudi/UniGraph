package com.unigraph.exception;

import java.time.LocalDateTime;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

public class ErrorResponse {
    private int    status;
    private String message;
    private LocalDateTime timestamp;

    public ErrorResponse(int status, String message) {
        this.status    = status;
        this.message   = message;
        this.timestamp = LocalDateTime.now();
    }

    public int             getStatus()    { return status; }
    public String          getMessage()   { return message; }
    public LocalDateTime   getTimestamp() { return timestamp; }
}