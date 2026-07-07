package com.unigraph.service.service;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Professor;

import java.util.List;

public interface ProfessorService {

    List<Professor> getAll();

    Professor getById(Long id);

    ApiResponse create(Professor professor);

    String update(Long id,
                  Professor professor);

    String delete(Long id);
}