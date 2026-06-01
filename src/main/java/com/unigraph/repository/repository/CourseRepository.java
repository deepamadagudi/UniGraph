package com.unigraph.repository.repository;

import com.unigraph.model.Course;

import java.util.List;

public interface CourseRepository {

    List<Course> findAll();

    Course findById(Long id);

    Long save(Course c);

    int update(Long id, Course c);

    int deleteById(Long id);

    int countEnrollments(Long courseId);
}