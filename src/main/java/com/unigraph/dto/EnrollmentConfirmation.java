package com.unigraph.dto;

public class EnrollmentConfirmation {
    private String studentName;
    private String studentEmail;
    private String courseName;
    private String departmentName;
    private int credits;

    public EnrollmentConfirmation(String studentName, String studentEmail,
                                  String courseName, String departmentName, int credits) {
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.courseName = courseName;
        this.departmentName = departmentName;
        this.credits = credits;
    }

    public String getStudentName() { return studentName; }
    public String getStudentEmail() { return studentEmail; }
    public String getCourseName() { return courseName; }
    public String getDepartmentName() { return departmentName; }
    public int getCredits() { return credits; }
}