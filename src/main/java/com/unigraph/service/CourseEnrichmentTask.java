package com.unigraph.service;

import com.unigraph.repository.repository.CourseRepository;
import com.unigraph.service.service.CourseEnrichmentResult;
import com.unigraph.service.service.OpenLibraryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class CourseEnrichmentTask {

    private static final Logger log = LoggerFactory.getLogger(CourseEnrichmentTask.class);
    private final OpenLibraryService openLibraryService;
    private final CourseRepository courseRepository;

    public CourseEnrichmentTask(OpenLibraryService openLibraryService, CourseRepository courseRepository) {
        this.openLibraryService = openLibraryService;
        this.courseRepository   = courseRepository;
    }

    @Async("asyncExecutor")         // ← runs in background thread
    public void enrichAsync(Long courseId, String courseTitle) {
        log.info("[enrichment-thread] Starting enrichment for courseId={}, title={}", courseId, courseTitle);
        try {
            CourseEnrichmentResult result = openLibraryService.enrichCourse(courseTitle);
            courseRepository.updateEnrichment(courseId, result.getIsbn(), result.getCoverUrl());
            log.info("[enrichment-thread] Enrichment saved for courseId={} — ISBN={}, CoverUrl={}",
                    courseId, result.getIsbn(), result.getCoverUrl());
        } catch (Exception e) {
            log.error("[enrichment-thread] Enrichment failed for courseId={}: {}", courseId, e.getMessage());
        }
    }
}