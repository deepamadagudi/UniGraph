package com.unigraph.controller;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Professor;
import com.unigraph.service.service.ProfessorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/professors")
public class ProfessorController {

    private final ProfessorService service;


    public ProfessorController(ProfessorService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Professor>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Professor> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> create(
            @RequestBody Professor professor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(professor));
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(
            @PathVariable Long id, @RequestBody Professor professor) {
        return ResponseEntity.ok(service.update(id, professor));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        return ResponseEntity.ok(service.delete(id));
    }
}