package com.unigraph.model;

public class Course {
    private Long id;
    private String name;
    private int credits;
    private int capacity;
    private Long deptId;

    public Course() {}
    public Course(Long id, String name, int credits, int capacity, Long deptId) {
        this.id = id; this.name = name; this.credits = credits;
        this.capacity = capacity; this.deptId = deptId;
    }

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
}