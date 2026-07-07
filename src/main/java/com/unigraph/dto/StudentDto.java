package com.unigraph.dto;

import com.unigraph.model.Course;
import java.util.List;

public class StudentDto {

    private Long id;
    private String name;
    private String email;
    private String mobileNumber;
    private String parentMobileNumber;
    private String city;      // ← add
    private String region;    // ← add
    private Double lat;       // ← add
    private Double lon;
    private List<Course> courses;

    public StudentDto() {
    }

    public StudentDto(Long id,
                      String name,
                      String email,
                      String mobileNumber,
                      String parentMobileNumber,
                      String city, String region, Double lat, Double lon,
                      List<Course> courses) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.parentMobileNumber = parentMobileNumber;
        this.courses = courses;
        this.city = city;
        this.region = region;
        this.lat = lat;
        this.lon = lon;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getParentMobileNumber() {
        return parentMobileNumber;
    }

    public void setParentMobileNumber(String parentMobileNumber) {
        this.parentMobileNumber = parentMobileNumber;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLon() { return lon; }
    public void setLon(Double lon) { this.lon = lon; }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

    @Override
    public String toString() {
        return "StudentDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", mobileNumber='" + mobileNumber + '\'' +
                ", parentMobileNumber='" + parentMobileNumber + '\'' +
                ", courses=" + courses +
                '}';
    }
}