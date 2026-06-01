package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Department;
import com.unigraph.repository.repositoryimplementation.DepartmentRepositoryimpl;
import com.unigraph.service.service.DepartmentService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class DepartmentServiceimpl implements DepartmentService {

    private final DepartmentRepositoryimpl repo;

    public DepartmentServiceimpl(DepartmentRepositoryimpl repo) {
        this.repo = repo;
    }

    public List<Department> getAll() {
        return repo.findAll();
    }

    public Department getById(Long id) {
        try {
            return repo.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(
                    "Department not found with id: " + id
            );
        }
    }

//    public String create(Department d) {
//        repo.save(d);
//        return "Department created successfully.";
//    }
public ApiResponse create(Department d) {

    Long deptId = repo.save(d);

    return new ApiResponse(
            Map.of("departmentId", deptId),
            "Department created successfully.",
            201
    );
}

    public String update(Long id, Department d) {
        getById(id); // throws if not found
        repo.update(id, d);
        return "Department updated successfully.";
    }

    public String delete(Long id) {
        getById(id); // throws if not found
        repo.deleteById(id);
        return "Department and all related courses deleted successfully.";
    }
}