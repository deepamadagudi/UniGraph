package com.unigraph.service.serviceimplementation;

import com.unigraph.exception.EnrollmentException;
import com.unigraph.exception.ResourceNotFoundException;
import com.unigraph.mail.ReportMailService;
import com.unigraph.model.Course;
import com.unigraph.model.EnrollmentDetail;
import com.unigraph.model.Student;
import com.unigraph.repository.repositoryimplementation.CourseRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.EnrollmentRepositoryimpl;
import com.unigraph.repository.repositoryimplementation.StudentRepositoryimpl;
import com.unigraph.service.service.EnrollmentService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.context.MessageSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EnrollmentServiceimpl implements EnrollmentService {
    private static final Logger log = LoggerFactory.getLogger(EnrollmentServiceimpl.class);
    private final EnrollmentRepositoryimpl enrollRepo;
    private final CourseRepositoryimpl courseRepo;
    private final StudentRepositoryimpl studentRepo;
    private static final int MAX_COURSE_CAPACITY = 30;
    private static final int MAX_STUDENT_COURSES  = 5;
    private final MessageSource messageSource;
    private final ReportMailService reportMailService;

    public EnrollmentServiceimpl(EnrollmentRepositoryimpl enrollRepo,
                                 CourseRepositoryimpl courseRepo,
                                 StudentRepositoryimpl studentRepo, MessageSource messageSource, ReportMailService reportMailService) {
        this.enrollRepo  = enrollRepo;
        this.courseRepo  = courseRepo;
        this.studentRepo = studentRepo;
        this.messageSource = messageSource;
        this.reportMailService = reportMailService;
    }

    public void enroll(Long studentId, Long courseId) {
        log.info("Enrollment request received. StudentId: {}, CourseId: {}", studentId, courseId);
        // Validate student exists
        try {
            studentRepo.findById(studentId);
            log.info("Student exists with id: {}", studentId);
        } catch (EmptyResultDataAccessException e) {
            log.error("Student not found with id: {}", studentId);
            throw new ResourceNotFoundException(
                    "Student not found with id: " + studentId
            );
        }

        // Validate course exists
        try {
            courseRepo.findById(courseId);
            log.info("Course exists with id: {}", courseId);
        } catch (EmptyResultDataAccessException e) {
            log.error("Course not found with id: {}", courseId);
            throw new ResourceNotFoundException("Course not found with id: " + courseId);
        }

        // course capacity
        int currentEnrollments = enrollRepo.countEnrollments(courseId);
        log.info("Current enrollments for course {} : {}",
                courseId, currentEnrollments);
        if (currentEnrollments >= MAX_COURSE_CAPACITY) {
            log.error("Course {} has reached maximum capacity", courseId);
            throw new EnrollmentException(
                    "Course " + courseId + " is full. Maximum capacity is 30.");
        }

        //student course limit
        int studentCourseCount = enrollRepo.countStudentCourses(studentId);
        log.info("Student {} is currently enrolled in {} courses", studentId, studentCourseCount);
        if (studentCourseCount >= MAX_STUDENT_COURSES) {
            log.error("Student {} has reached maximum course limit", studentId);
            throw new EnrollmentException("Student " + studentId + " is already enrolled in 5 courses.");
        }
        enrollRepo.enroll(studentId, courseId);
        Student student = studentRepo.findById(studentId);
        List<Course> courses = courseRepo.findCoursesByStudentId(studentId);
//        reportMailService.sendStudentRegistrationEmail(student, courses);
        log.info("Enrollment successful. StudentId: {}, CourseId: {}", studentId, courseId);
    }

    public List<EnrollmentDetail> getAllEnrollments() {
        log.info("Fetching all enrollment details");
        return enrollRepo.findAllWithDetails();
    }

    public List<Course> getStudentCourses(Long studentId) {
        log.info("Fetching courses for student id: {}", studentId);
        try {
            studentRepo.findById(studentId);
        } catch (EmptyResultDataAccessException e) {
            log.error("Student not found with id: {}", studentId);
            throw new ResourceNotFoundException(
                    "Student not found with id: " + studentId
            );
        }
        log.info("Fetching enrolled courses for student id: {}", studentId);
        return courseRepo.findCoursesByStudentId(studentId);
    }
}