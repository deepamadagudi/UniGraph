package com.unigraph.dto;

import java.util.List;

public class BatchEnrollmentSummary {
    private int totalRows;
    private int successCount;
    private int failureCount;
    private List<BatchEnrollmentRowResult> details;

    public BatchEnrollmentSummary(int totalRows, int successCount, int failureCount,
                                  List<BatchEnrollmentRowResult> details) {
        this.totalRows = totalRows;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.details = details;
    }
    public int getTotalRows() { return totalRows; }
    public int getSuccessCount() { return successCount; }
    public int getFailureCount() { return failureCount; }
    public List<BatchEnrollmentRowResult> getDetails() { return details; }
}