package com.unigraph.controller;

import com.unigraph.dto.StudentDto;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Student;
import com.unigraph.service.serviceimplementation.StudentServiceimpl;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);// Annotation based injection
    private final StudentServiceimpl service;
    public StudentController(StudentServiceimpl service) {
        this.service = service;
    }

    @GetMapping("/Allstudents")
    public ResponseEntity<List<StudentDto>> getAll() {
        log.info("GET /students request received");
        List<StudentDto> students = service.getAllStudentsWithCourses();
        log.info("Fetched {} students", students.size());
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getById(@PathVariable Long id) {
        log.info("GET /students/{} request received", id);
        StudentDto student = service.getStudentWithCourses(id);
        log.info("Student found with id={}", id);
        return ResponseEntity.ok(student);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> create(@RequestBody @Valid Student s) {
        log.info("POST /students request received. Name={}, Email={}", s.getName(), s.getEmail());
                //couses detail also you have to retun
        ApiResponse response = service.create(s);
        log.info("Student created successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update( @Valid
            @PathVariable Long id,
            @RequestBody Student s) {
        log.info("PUT /students/{} request received", id);
        String response = service.update(id, s);
        log.info("Student updated successfully. id={}", id);
        return ResponseEntity.ok(response);
    }
    // other way of logs

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        log.info("DELETE /students/{} request received", id);
        String response = service.delete(id);
        log.info("Student deleted successfully. id={}", id);
        return ResponseEntity.ok(response);
    }
}