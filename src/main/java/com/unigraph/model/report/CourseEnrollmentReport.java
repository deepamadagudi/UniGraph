package com.unigraph.model.report;

import com.unigraph.model.Student;
import java.util.List;

public class CourseEnrollmentReport {

    private Long         courseId;
    private String       courseName;
    private int          credits;
    private int          capacity;
    private int          enrolledCount;
    private int          availableSeats;
    private List<Student> enrolledStudents;

    public CourseEnrollmentReport() {}

    public CourseEnrollmentReport(Long courseId, String courseName,
                                  int credits, int capacity,
                                  int enrolledCount,
                                  List<Student> enrolledStudents) {
        this.courseId         = courseId;
        this.courseName       = courseName;
        this.credits          = credits;
        this.capacity         = capacity;
        this.enrolledCount    = enrolledCount;
        this.availableSeats   = capacity - enrolledCount;
        this.enrolledStudents = enrolledStudents;
    }

    public Long          getCourseId()         { return courseId; }
    public String        getCourseName()       { return courseName; }
    public int           getCredits()          { return credits; }
    public int           getCapacity()         { return capacity; }
    public int           getEnrolledCount()    { return enrolledCount; }
    public int           getAvailableSeats()   { return availableSeats; }
    public List<Student> getEnrolledStudents() { return enrolledStudents; }
}