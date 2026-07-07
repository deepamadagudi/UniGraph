package com.unigraph.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class EnrollmentDetail {

    @NotNull(message = "Student ID is required")
    @Positive(message = "Student ID must be positive")
    private Long studentId;

    @NotBlank(message = "Student name is required")
    @Size(min = 2, max = 100,
            message = "Student name must be between 2 and 100 characters")
    private String studentName;

    @NotNull(message = "Course ID is required")
    @Positive(message = "Course ID must be positive")
    private Long courseId;

    @NotBlank(message = "Course name is required")
    @Size(min = 2, max = 100,
            message = "Course name must be between 2 and 100 characters")
    private String courseName;

    public EnrollmentDetail() {}

    public EnrollmentDetail(Long studentId, String studentName,
                            Long courseId,  String courseName) {
        this.studentId   = studentId;
        this.studentName = studentName;
        this.courseId    = courseId;
        this.courseName  = courseName;
    }

    public Long   getStudentId()                  { return studentId; }
    public void   setStudentId(Long studentId)    { this.studentId = studentId; }
    public String getStudentName()                { return studentName; }
    public void   setStudentName(String n)        { this.studentName = n; }
    public Long   getCourseId()                   { return courseId; }
    public void   setCourseId(Long courseId)      { this.courseId = courseId; }
    public String getCourseName()                 { return courseName; }
    public void   setCourseName(String n)         { this.courseName = n; }
}