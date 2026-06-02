package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Student;
import com.unigraph.repository.repository.StudentRepository;
import com.unigraph.service.service.StudentService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import org.springframework.context.MessageSource;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class StudentServiceimpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceimpl.class);
    private final StudentRepository repo;
    private final MessageSource messageSource;

    public StudentServiceimpl(StudentRepository repo, MessageSource messageSource) {this.repo = repo;this.messageSource = messageSource;}

    @Override
    public List<Student> getAll() {
        log.info("Fetching all students");
        return repo.findAll();
    }

    public Student getById(Long id) {
        log.info("Fetching student with id: {}", id);
        try {
            return repo.findById(id);
        } catch (EmptyResultDataAccessException e) {
            log.error("Student not found with id: {}", id);
            throw new ResourceNotFoundException(
                    messageSource.getMessage("student.not.found", new Object[]{id}, Locale.getDefault()));
        }
    }

    public ApiResponse create(Student s) {
        log.info("Creating student with email: {}", s.getEmail());
        try {
            Long generatedId = repo.save(s);
            log.info("Student created successfully with id: {}", generatedId);
            return new ApiResponse(
                    Map.of("studentId", generatedId),
                    messageSource.getMessage(
                            "student.created", null, Locale.getDefault()), 201);
        } catch (DuplicateKeyException e) {
            log.error("Student already exists with email: {}", s.getEmail());
            throw new DuplicateKeyException(
                    messageSource.getMessage("student.already.exists", new Object[]{s.getEmail()}, Locale.getDefault()));
        }
    }

    public String update(Long id, Student s) {
        log.info("Updating student with id: {}", id);
        getById(id); // throws if not found
        repo.update(id, s);
        log.info("Student updated successfully with id: {}", id);
        return messageSource.getMessage("student.updated", null, Locale.getDefault());

    }

    public String delete(Long id) {
        log.info("Deleting student with id: {}", id);
        getById(id); // throws if not found
        repo.deleteById(id);
        log.info("Student deleted successfully with id: {}", id);
        return messageSource.getMessage("student.deleted", null, Locale.getDefault());
    }
}