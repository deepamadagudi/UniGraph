package com.unigraph.controller;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Course;
import com.unigraph.model.EnrollmentDetail;
import com.unigraph.repository.repository.CourseRepository;
import com.unigraph.repository.repositoryimplementation.EnrollmentRepositoryimpl;
import com.unigraph.service.service.EnrollmentService;
import com.unigraph.service.serviceimplementation.EnrollmentServiceimpl;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class EnrollmentController {

    // call it from service layer
    private static final Logger log = LoggerFactory.getLogger(EnrollmentController.class);
    private final EnrollmentService service;
    private final EnrollmentRepositoryimpl repo;
    private final CourseRepository courseRepository;
    private final MessageSource messageSource;

    public EnrollmentController(EnrollmentServiceimpl service, EnrollmentRepositoryimpl repo, CourseRepository courseRepository, MessageSource messageSource) {
        this.service = service;
        this.repo    = repo;
        this.courseRepository = courseRepository;
        this.messageSource = messageSource;
    }

    @GetMapping("/Allenrollments")
    public List<EnrollmentDetail> getAll() {
        log.info("Received request to fetch all enrollments");
        return service.getAllEnrollments();
    }

    @PostMapping("/enrollments")
    public ResponseEntity<ApiResponse> enroll(
            @RequestBody @Valid Map<String, Long> body) {
        Long studentId = body.get("studentId");
        Long courseId  = body.get("courseId");
        log.info("Received enrollment request for studentId={} and courseId={}", studentId, courseId);
        service.enroll(studentId, courseId);
        ApiResponse response = new ApiResponse(
                Map.of(
                        "studentId", studentId,
                        "courseId", courseId
                ),
                messageSource.getMessage("enrollment.success", null, Locale.getDefault()), 200);
        log.info("Enrollment completed successfully for studentId={} and courseId={}", studentId, courseId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/students/{id}/courses")
    public List<Course> getStudentCourses(@PathVariable Long id) {
        log.info("Received request to fetch courses for studentId={}", id);
        return courseRepository.findCoursesByStudentId(id);
    }
}