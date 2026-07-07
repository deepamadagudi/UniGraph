package com.unigraph.service.service;

public class CourseEnrichmentResult {
    private final String isbn;
    private final String coverUrl;

    public CourseEnrichmentResult(String isbn, String coverUrl) {
        this.isbn     = isbn;
        this.coverUrl = coverUrl;
    }

    public String getIsbn()     { return isbn; }
    public String getCoverUrl() { return coverUrl; }
}