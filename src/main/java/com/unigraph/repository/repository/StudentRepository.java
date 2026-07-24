package com.unigraph.repository.repository;

import com.unigraph.model.Student;
import java.util.List;

public interface StudentRepository {

    List<Student> findAll();

    Student findById(Long id);

    Long save(Student s);

    int update(Long id, Student s);

    int deleteById(Long id);

    Student findByEmail(String email);
}