package com.unigraph.service.service;

import com.unigraph.model.ApiResponse;
import com.unigraph.model.Course;

import java.util.List;

public interface CourseService {

    List<Course> getAll();

    List<Course> getFullCourses();

    Course getById(Long id);

    ApiResponse create(Course c);

    String update(Long id, Course c);

    String delete(Long id);
}