package com.unigraph.controller;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Course;
import com.unigraph.model.EnrollmentDetail;
import com.unigraph.repository.repositoryimplementation.EnrollmentRepositoryimpl;
import com.unigraph.service.service.EnrollmentService;
import com.unigraph.service.serviceimplementation.EnrollmentServiceimpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
public class EnrollmentController {

    private final EnrollmentService service;
    private final EnrollmentRepositoryimpl repo;

    public EnrollmentController(EnrollmentServiceimpl service,
                                EnrollmentRepositoryimpl repo) {
        this.service = service;
        this.repo    = repo;
    }

    @GetMapping("/enrollments")
    public List<EnrollmentDetail> getAll() {
        return service.getAllEnrollments();
    }

//    @PostMapping("/enrollments")
//    public ResponseEntity<String> enroll(@RequestBody Map<String, Long> body) {
//        service.enroll(body.get("studentId"), body.get("courseId"));
//        return ResponseEntity.ok("Enrollment successful.");
//    }
@PostMapping("/enrollments")
public ResponseEntity<ApiResponse> enroll(
        @RequestBody Map<String, Long> body) {

    Long studentId = body.get("studentId");
    Long courseId  = body.get("courseId");

    service.enroll(studentId, courseId);

    ApiResponse response = new ApiResponse(

            Map.of(
                    "studentId", studentId,
                    "courseId", courseId
            ),

            "Enrollment successful.",

            200
    );

    return ResponseEntity.ok(response);
}

    @GetMapping("/students/{id}/courses")
    public List<Course> getStudentCourses(@PathVariable Long id) {
        return repo.findCoursesByStudentId(id);
    }
}