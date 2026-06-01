package com.unigraph.service.service;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Student;

import java.util.List;

public interface StudentService {

    List<Student> getAll();

    Student getById(Long id);

    ApiResponse create(Student s);

    String update(Long id, Student s);

    String delete(Long id);
}