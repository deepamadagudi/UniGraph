package com.unigraph.repository.repository;

import com.unigraph.dto.CourseLookupResult;
import com.unigraph.model.Course;
import java.util.List;

public interface CourseRepository {

    List<Course> findAll();

    int countEnrollments(Long courseId);

    Course findById(Long id);

    Long save(Course c);

    int update(Long id, Course c);

    int deleteById(Long id);

    List<Course> findCoursesByStudentId(Long studentId);

    int  deleteByDepartmentId(Long deptId);

    int updateEnrichment(Long courseId, String isbn, String coverUrl);

    CourseLookupResult findCourseByNameAndDepartment(String courseName, String departmentName);

}