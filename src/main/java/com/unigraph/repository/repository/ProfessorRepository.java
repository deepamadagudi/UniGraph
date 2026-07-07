package com.unigraph.repository.repository;

import com.unigraph.model.Professor;
import java.util.List;

public interface ProfessorRepository {

    List<Professor> findAll();

    Professor findById(Long id);

    Long save(Professor professor);

    int update(Long id, Professor professor);

    int deleteById(Long id);
}