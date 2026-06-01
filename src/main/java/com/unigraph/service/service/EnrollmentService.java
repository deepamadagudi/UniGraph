package com.unigraph.service.service;

import com.unigraph.model.Course;
import com.unigraph.model.EnrollmentDetail;

import java.util.List;

public interface EnrollmentService {

     void enroll(Long studentId, Long courseId);

     List<EnrollmentDetail> getAllEnrollments();

    List<Course> getStudentCourses(Long studentId);

}
