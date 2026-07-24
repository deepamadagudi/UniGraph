package com.unigraph.repository.repository;

import com.unigraph.model.Course;
import com.unigraph.model.EnrollmentDetail;

import java.util.List;

public interface EnrollmentRepository {

        int countStudentCourses(Long studentId);

        int enroll(Long studentId, Long courseId);

        List<EnrollmentDetail> findAllWithDetails();

        int countEnrollments(Long courseId);

        int deleteByDepartmentId(Long deptId);

        List<Course> findCoursesByStudentId(Long studentId);

        boolean existsByStudentAndCourse(Long studentId, Long courseId);
}

