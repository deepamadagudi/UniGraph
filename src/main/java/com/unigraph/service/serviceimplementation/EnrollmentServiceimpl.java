package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.EnrollmentException;
import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.model.Course;
import com.unigraph.model.EnrollmentDetail;
import com.unigraph.repository.repositoryimplementation.CourseRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.EnrollmentRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.StudentRepositoryimpl;
import com.unigraph.service.service.EnrollmentService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EnrollmentServiceimpl implements EnrollmentService {
    private final EnrollmentRepositoryimpl enrollRepo;
    private final CourseRepositoryimpl courseRepo;
    private final StudentRepositoryimpl studentRepo;

    private static final int MAX_COURSE_CAPACITY = 3;
    private static final int MAX_STUDENT_COURSES  = 5;

    public EnrollmentServiceimpl(EnrollmentRepositoryimpl enrollRepo,
                                 CourseRepositoryimpl courseRepo,
                                 StudentRepositoryimpl studentRepo) {
        this.enrollRepo  = enrollRepo;
        this.courseRepo  = courseRepo;
        this.studentRepo = studentRepo;
    }

    public void enroll(Long studentId, Long courseId) {

        // Validate student exists
        try {
            studentRepo.findById(studentId);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(
                    "Student not found with id: " + studentId
            );
        }

        // Validate course exists
        try {
            courseRepo.findById(courseId);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(
                    "Course not found with id: " + courseId
            );
        }

        // course capacity
        int currentEnrollments = courseRepo.countEnrollments(courseId);
        if (currentEnrollments >= MAX_COURSE_CAPACITY) {
            throw new EnrollmentException(
                    "Course " + courseId + " is full. Maximum capacity is 30."
            );
        }

        //student course limit
        int studentCourseCount = enrollRepo.countStudentCourses(studentId);
        if (studentCourseCount >= MAX_STUDENT_COURSES) {
            throw new EnrollmentException(
                    "Student " + studentId + " is already enrolled in 5 courses."
            );
        }

        // All checks passed — insert into join table
        enrollRepo.enroll(studentId, courseId);
    }

    public List<EnrollmentDetail> getAllEnrollments() {
        return enrollRepo.findAllWithDetails();
    }

    public List<Course> getStudentCourses(Long studentId) {
        try {
            studentRepo.findById(studentId);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException(
                    "Student not found with id: " + studentId
            );
        }
        return enrollRepo.findCoursesByStudentId(studentId);
    }
}