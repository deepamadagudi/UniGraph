package com.unigraph.dto;

public class BatchEnrollmentRowResult {
    private int rowNumber;
    private String email;
    private boolean success;
    private String message;

    public BatchEnrollmentRowResult(int rowNumber, String email, boolean success, String message) {
        this.rowNumber = rowNumber;
        this.email = email;
        this.success = success;
        this.message = message;
    }
    public int getRowNumber() { return rowNumber; }
    public String getEmail() { return email; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}