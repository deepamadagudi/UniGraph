package com.unigraph.service.service;

import com.unigraph.service.service.CourseEnrichmentResult;

public interface OpenLibraryService {
    CourseEnrichmentResult enrichCourse(String courseTitle);
}