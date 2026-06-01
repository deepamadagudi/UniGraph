package com.unigraph.model;

public class Department {
    private Long id;
    private String name;
    private String head;

    // Constructors
    public Department() {}
    public Department(Long id, String name, String head) {
        this.id = id; this.name = name; this.head = head;
    }

    // Getters & Setters
    public Long getId()          { return id; }
    public void setId(Long id)   { this.id = id; }
    public String getName()      { return name; }
    public void setName(String n){ this.name = n; }
    public String getHead()      { return head; }
    public void setHead(String h){ this.head = h; }
}