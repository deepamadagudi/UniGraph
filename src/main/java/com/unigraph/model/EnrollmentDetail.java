package com.unigraph.model;

public class EnrollmentDetail {

    private Long   studentId;
    private String studentName;
    private Long   courseId;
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