package com.unigraph.service.service;

import com.unigraph.dto.StudentDto;
import com.unigraph.model.ApiResponse;
import com.unigraph.model.Student;

import java.util.List;

public interface StudentService {

    List<StudentDto> getAllStudentsWithCourses();

    Student getById(Long id);

    ApiResponse create(Student s);

    String update(Long id, Student s);

    String delete(Long id);

    StudentDto getStudentWithCourses(Long id);
}