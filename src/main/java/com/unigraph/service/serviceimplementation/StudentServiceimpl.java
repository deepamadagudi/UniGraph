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

@Service
public class StudentServiceimpl implements StudentService {

    private final StudentRepository repo;


    public StudentServiceimpl(StudentRepository repo) {
        this.repo = repo;
    }


    @Override
    public List<Student> getAll() {
        return repo.findAll();
    }

    public Student getById(Long id) {
        try {
            return repo.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(
                    "Student not found with id: " + id
            );
        }
    }

//    public String create(Student s) {
//        try {
//            repo.save(s);
//            return "Student created successfully.";
//        } catch (DuplicateKeyException e) {
//            throw new DuplicateKeyException(
//                    "A student with email " + s.getEmail() + " already exists."
//            );
//        }
//    }

    public ApiResponse create(Student s) {

        try {

            Long generatedId = repo.save(s);

            return new ApiResponse(
                    Map.of("studentId", generatedId),
                    "Student created successfully.",
                    201
            );

        } catch (DuplicateKeyException e) {

            throw new DuplicateKeyException(
                    "A student with email "
                            + s.getEmail()
                            + " already exists."
            );
        }
    }

    public String update(Long id, Student s) {
        getById(id); // throws if not found
        repo.update(id, s);
        return "Student updated successfully.";
    }

    public String delete(Long id) {
        getById(id); // throws if not found
        repo.deleteById(id);
        return "Student and all enrollments deleted successfully.";
    }
}