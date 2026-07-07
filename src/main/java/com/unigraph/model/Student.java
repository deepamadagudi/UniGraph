package com.unigraph.model;

import com.unigraph.validation.VietnamesePhone;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class Student {

    private Long   id;

    @NotBlank(message = "Student name is required")
    @Size(min = 2, max = 100, message = "Student name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @VietnamesePhone
    private String mobileNumber;

    @VietnamesePhone
    private String parentMobileNumber;

    private String city;
    private String region;
    private Double lat;
    private Double lon;

    public Student() {}

    public Student(Long id, String name, String email) {
        this.id    = id;
        this.name  = name;
        this.email = email;
    }

    public Student(Long id, String name, String email,
                   String mobileNumber, String parentMobileNumber, String city) {
        this.id                 = id;
        this.name               = name;
        this.email              = email;
        this.mobileNumber       = mobileNumber;
        this.parentMobileNumber = parentMobileNumber;
        this.city               = city;
    }

    public Long   getId()                          { return id; }
    public void   setId(Long id)                   { this.id = id; }
    public String getName()                        { return name; }
    public void   setName(String name)             { this.name = name; }
    public String getEmail()                       { return email; }
    public void   setEmail(String email)           { this.email = email; }
    public String getMobileNumber()                { return mobileNumber; }
    public void   setMobileNumber(String m)        { this.mobileNumber = m; }
    public String getParentMobileNumber()          { return parentMobileNumber; }
    public void   setParentMobileNumber(String p)  { this.parentMobileNumber = p; }
    public String getCity()                        { return city; }
    public void   setCity(String city)             { this.city = city; }
    public String getRegion()                      { return region; }
    public void   setRegion(String region)         { this.region = region; }
    public Double getLat()                         { return lat; }
    public void   setLat(Double lat)               { this.lat = lat; }
    public Double getLon()                         { return lon; }
    public void   setLon(Double lon)               { this.lon = lon; }
}