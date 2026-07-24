package com.unigraph.repository.repository;

import com.unigraph.model.Course;
import com.unigraph.model.Department;
import com.unigraph.model.Student;

import java.util.List;

public interface DepartmentRepository {

//    List<Course> findAll();
//
//    Course findById(Long id);

    List<Department> findAll();
    // ← Department not Course
    Department       findById(Long id);

    Long save(Department d);

    int update(Long id, Department d);

    int deleteById(Long id);

    List<Course>  findCoursesByDeptId(Long deptId);

    // fetch all students enrolled in a course
    List<Student> findStudentsByCourseId(Long courseId);

    // count enrollments for a course
    int           countEnrollmentsByCourseId(Long courseId);

    void deleteDepartment(Long departmentId);
}