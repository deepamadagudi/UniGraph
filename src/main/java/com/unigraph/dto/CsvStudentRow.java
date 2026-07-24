package com.unigraph.dto;

public class CsvStudentRow {
    private int rowNumber;
    private String name;
    private String email;
    private String city;
    private String mobileNumber;
    private String courseName;
    private String departmentName;

    public CsvStudentRow(int rowNumber, String name, String email, String city,
                         String mobileNumber, String courseName, String departmentName) {
        this.rowNumber = rowNumber;
        this.name = name;
        this.email = email;
        this.city = city;
        this.mobileNumber = mobileNumber;
        this.courseName = courseName;
        this.departmentName = departmentName;
    }

    public int getRowNumber() { return rowNumber; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCity() { return city; }
    public String getMobileNumber() { return mobileNumber; }
    public String getCourseName() { return courseName; }
    public String getDepartmentName() { return departmentName; }
}