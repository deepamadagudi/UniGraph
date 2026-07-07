package com.unigraph.model;

import jakarta.validation.constraints.NotNull;

public class Enrollment {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    public Enrollment() {}

    public Enrollment(Long studentId, Long courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
    }

    public Long getStudentId()             { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId()              { return courseId; }
    public void setCourseId(Long courseId)  { this.courseId = courseId; }
}