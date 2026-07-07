package com.unigraph.controller;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Course;
import com.unigraph.service.service.CourseService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);
    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @GetMapping("/Allcourses")
    public ResponseEntity<List<Course>> getAll() {
        log.info("Received request to fetch all courses");
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/full")
    public ResponseEntity<List<Course>> getFullCourses() {
        log.info("GET /courses/full request received");
        List<Course> courses = service.getFullCourses();
        log.info("Found {} full courses", courses.size());
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getById(@PathVariable Long id) {
        log.info("Received request to fetch course with id={}", id);
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> create(@RequestBody @Valid  Course c) {
        log.info("Received request to create course with name={}", c.getName());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(c));
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody Course c) {
        log.info("Received request to update course with id={}", id);
        return ResponseEntity.ok(service.update(id, c));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        log.info("Received request to delete course with id={}", id);
        return ResponseEntity.ok(service.delete(id));
    }
}