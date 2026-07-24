package com.unigraph.model.report;

import java.util.List;

public class DepartmentReportSummary {

    private int                     totalDepartments;
    private int                     totalCourses;
    private int                     totalEnrollments;
    private List<DepartmentReport>  departments;

    public DepartmentReportSummary(List<DepartmentReport> departments) {
        this.departments       = departments;
        this.totalDepartments  = departments.size();
        this.totalCourses      = departments.stream()
                .mapToInt(DepartmentReport::getTotalCourses)
                .sum();
        this.totalEnrollments  = departments.stream()
                .mapToInt(DepartmentReport::getTotalEnrollments)
                .sum();
    }

    public int                    getTotalDepartments()  { return totalDepartments; }
    public int                    getTotalCourses()      { return totalCourses; }
    public int                    getTotalEnrollments()  { return totalEnrollments; }
    public List<DepartmentReport> getDepartments()       { return departments; }
}