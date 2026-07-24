package com.unigraph.model.report;

import java.util.List;

public class DepartmentReport {

    private Long                       departmentId;
    private String                     departmentName;
    private String                     head;
    private int                        totalCourses;
    private int                        totalEnrollments;
    private List<CourseEnrollmentReport> courses;

    public DepartmentReport() {}

    public DepartmentReport(Long departmentId, String departmentName,
                            String head,
                            List<CourseEnrollmentReport> courses) {
        this.departmentId      = departmentId;
        this.departmentName    = departmentName;
        this.head              = head;
        this.courses           = courses;
        this.totalCourses      = courses.size();
        this.totalEnrollments  = courses.stream()
                .mapToInt(CourseEnrollmentReport::getEnrolledCount)
                .sum();
    }

    public Long                         getDepartmentId()     { return departmentId; }
    public String                       getDepartmentName()   { return departmentName; }
    public String                       getHead()             { return head; }
    public int                          getTotalCourses()     { return totalCourses; }
    public int                          getTotalEnrollments() { return totalEnrollments; }
    public List<CourseEnrollmentReport> getCourses()          { return courses; }
}