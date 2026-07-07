package com.unigraph.model;
import jakarta.validation.constraints.*;
public class Course {
    private Long id;

    @NotBlank(message = "Course name is required")
    @Size(min = 3, max = 100, message = "Course name must be between 3 and 100 characters")
    private String name;

    @Min(value = 1, message = "Credits must be at least 1")
    @Max(value = 10, message = "Credits cannot exceed 10")
    private int credits;

    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 500, message = "Capacity cannot exceed 500")
    private int capacity;

    @NotNull(message = "Department is required")
    private Long deptId;

    private Long professorId;
    private String suggestedIsbn;
    private String coverUrl;

    public Course() {}
    public Course(Long id, String name, int credits, int capacity, Long deptId, Long professorId, String suggestedIsbn, String coverUrl) {
        this.id = id; this.name = name; this.credits = credits;
        this.capacity = capacity; this.deptId = deptId;this.professorId = professorId;this.suggestedIsbn = suggestedIsbn;
        this.coverUrl = coverUrl;
    }
    //validations for values ; custome validations
    public Long getId()              { return id; }
    public void setId(Long id)       { this.id = id; }
    public String getName()          { return name; }
    public void setName(String n)    { this.name = n; }
    public int getCredits()          { return credits; }
    public void setCredits(int c)    { this.credits = c; }
    public int getCapacity()         { return capacity; }
    public void setCapacity(int cap) { this.capacity = cap; }
    public Long getDeptId()          { return deptId; }
    public void setDeptId(Long d)    { this.deptId = d; }
    public Long getProfessorId()     {return professorId;}
    public void setProfessorId(Long professorId) {this.professorId = professorId;}
    public String getSuggestedIsbn() { return suggestedIsbn; }
    public void setSuggestedIsbn(String suggestedIsbn) { this.suggestedIsbn = suggestedIsbn; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
}