package com.unigraph.dto;

public class ChunkRowOutcome {
    private final int rowNumber;
    private final String email;
    private final boolean success;
    private final String message;

    private ChunkRowOutcome(int rowNumber, String email, boolean success, String message) {
        this.rowNumber = rowNumber;
        this.email = email;
        this.success = success;
        this.message = message;
    }

    public static ChunkRowOutcome success(int rowNumber, String email) {
        return new ChunkRowOutcome(rowNumber, email, true, "Enrolled successfully");
    }

    public static ChunkRowOutcome failure(int rowNumber, String email, String message) {
        return new ChunkRowOutcome(rowNumber, email, false, message);
    }

    public int getRowNumber() { return rowNumber; }
    public String getEmail() { return email; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}