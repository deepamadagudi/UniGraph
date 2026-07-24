package com.unigraph.dto;

public class CourseLookupResult {
    private Long courseId;
    private int credits;
    private String departmentName;

    public CourseLookupResult(Long courseId, int credits, String departmentName) {
        this.courseId = courseId;
        this.credits = credits;
        this.departmentName = departmentName;
    }
    public Long getCourseId() { return courseId; }
    public int getCredits() { return credits; }
    public String getDepartmentName() { return departmentName; }
}