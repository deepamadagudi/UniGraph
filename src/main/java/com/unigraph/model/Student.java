package com.unigraph.model;

public class Student {
    private Long id;
    private String name;
    private String email;

    public Student() {}
    public Student(Long id, String name, String email) {
        this.id = id; this.name = name; this.email = email;
    }

    public Long getId()            { return id; }
    public void setId(Long id)     { this.id = id; }
    public String getName()        { return name; }
    public void setName(String n)  { this.name = n; }
    public String getEmail()       { return email; }
    public void setEmail(String e) { this.email = e; }
}