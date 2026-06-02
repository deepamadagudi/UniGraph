package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Department;
import com.unigraph.repository.repositoryimplementation.DepartmentRepositoryimpl;
import com.unigraph.service.service.DepartmentService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class DepartmentServiceimpl implements DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentServiceimpl.class);
    private final DepartmentRepositoryimpl repo;
    private final MessageSource messageSource;

    public DepartmentServiceimpl(DepartmentRepositoryimpl repo, MessageSource messageSource) {
        this.repo = repo;
        this.messageSource = messageSource;
    }

    public List<Department> getAll() {
        log.info("Fetching all departments");
        return repo.findAll();
    }

    public Department getById(Long id) {
        log.info("Fetching department with id: {}", id);
        try {
            return repo.findById(id);
        } catch (EmptyResultDataAccessException e) {
            log.error("Department not found with id: {}", id);
            throw new ResourceNotFoundException(
                    messageSource.getMessage("department.not.found", new Object[]{id}, Locale.getDefault()));

        }
    }

    public ApiResponse create(Department d) {
        log.info("Creating department with name: {}", d.getName());
        Long deptId = repo.save(d);
        log.info("Department created successfully with id: {}", deptId);
        return new ApiResponse(
                Map.of("departmentId", deptId),
                messageSource.getMessage("department.created", null, Locale.getDefault()), 201
        );
    }

    public String update(Long id, Department d) {
        log.info("Updating department with id: {}", id);
        getById(id); // throws if not found
        repo.update(id, d);
        log.info("Department updated successfully with id: {}", id);
        return messageSource.getMessage("department.updated", null, Locale.getDefault());
    }

    public String delete(Long id) {
        log.info("Deleting department with id: {}", id);
        getById(id);
        repo.deleteById(id);// call enrolment repo delete, -> course -> department
        // all the repo layer should be in repo
        // transaction : enclose this in transation.
        log.info("Department deleted successfully with id: {}", id);
       return messageSource.getMessage("department.deleted", null, Locale.getDefault());
    }
}