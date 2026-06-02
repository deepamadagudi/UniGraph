package com.unigraph.controller;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Student;
import com.unigraph.service.serviceimplementation.StudentServiceimpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);
    private final StudentServiceimpl service;
    public StudentController(StudentServiceimpl service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAll() {
        log.info("GET /students request received");
        List<Student> students = service.getAll();
        log.info("Fetched {} students", students.size());
        return ResponseEntity.ok(students);
        //use "Getstudent" at the end of the API
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        log.info("GET /students/{} request received", id);
        Student student = service.getById(id);
        log.info("Student found with id={}", id);
        return ResponseEntity.ok(student);
    }

    @PostMapping
    public ResponseEntity<ApiResponse> create(@RequestBody Student s) {
        log.info(
                "POST /students request received. Name={}, Email={}",
                s.getName(),
                s.getEmail()
                //couses detail also you have to retun
        );
        ApiResponse response = service.create(s);
        log.info("Student created successfully");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(
            @PathVariable Long id,
            @RequestBody Student s) {
        log.info("PUT /students/{} request received", id);
        String response = service.update(id, s);
        log.info("Student updated successfully. id={}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        log.info("DELETE /students/{} request received", id);
        String response = service.delete(id);
        log.info("Student deleted successfully. id={}", id);
        return ResponseEntity.ok(response);
    }
}