package com.unigraph.controller;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Department;
import com.unigraph.model.report.DepartmentReport;
import com.unigraph.model.report.DepartmentReportSummary;
import com.unigraph.service.service.DepartmentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private static final Logger log = LoggerFactory.getLogger(DepartmentController.class);
    private final DepartmentService service;


    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    @GetMapping("/Alldepartments")
    public List<Department> getAll() {
        log.info("Received request to fetch all departments");
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Department> getById(@PathVariable Long id) {
        log.info("Received request to fetch department with id={}", id);
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> create(@RequestBody @Valid Department d) {
        log.info("Received request to create department with name={}", d.getName());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(d));
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody Department d) {
        log.info("Received request to update department with id={}", id);
        return ResponseEntity.ok(service.update(id, d));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        log.info("Received request to delete department with id={}", id);
        return ResponseEntity.ok(service.delete(id));
    }

    @GetMapping("/report")
    public ResponseEntity<?> getDepartmentReport(
            @RequestParam(required = false) Long id) {
        // id was passed → return single department report
        if (id != null) {
            log.info("GET /departments/report?id={}", id);
            DepartmentReport report = service.getDepartmentReportById(id);
            return ResponseEntity.ok(report);
        }
        // id was NOT passed → return all departments report
        log.info("GET /departments/report — all departments");
        DepartmentReportSummary summary = service.getAllDepartmentReports();
        return ResponseEntity.ok(summary);
    }
}