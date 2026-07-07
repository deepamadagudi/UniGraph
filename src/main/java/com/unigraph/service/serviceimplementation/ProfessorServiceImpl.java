package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Professor;
import com.unigraph.repository.repositoryimplementation.DepartmentRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.ProfessorRepositoryImpl;
import com.unigraph.service.service.ProfessorService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ProfessorServiceImpl implements ProfessorService {

    private final ProfessorRepositoryImpl repo;
    private final DepartmentRepositoryimpl departmentRepo;

    public ProfessorServiceImpl(
            ProfessorRepositoryImpl repo,
            DepartmentRepositoryimpl departmentRepo) {

        this.repo = repo;
        this.departmentRepo = departmentRepo;
    }

    @Override
    public List<Professor> getAll() {
        return repo.findAll();
    }

    @Override
    public Professor getById(Long id) {
        try {
            return repo.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(
                    "Professor not found with id: " + id);
        }
    }

    @Override
    public ApiResponse create(Professor professor) {

        try {
            departmentRepo.findById(professor.getDeptId());
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(
                    "Department not found with id: "
                            + professor.getDeptId());
        }

        Long professorId = repo.save(professor);

        return new ApiResponse(
                Map.of("professorId", professorId),
                "Professor created successfully.",
                201
        );
    }

    @Override
    public String update(Long id,
                         Professor professor) {

        getById(id);

        try {
            departmentRepo.findById(professor.getDeptId());
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(
                    "Department not found with id: "
                            + professor.getDeptId());
        }

        repo.update(id, professor);

        return "Professor updated successfully.";
    }

    @Override
    public String delete(Long id) {

        getById(id);

        repo.deleteById(id);

        return "Professor deleted successfully.";
    }
}