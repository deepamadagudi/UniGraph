package com.unigraph.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class Department {
    private Long id;

    @NotBlank(message = "Department name is required")
    @Size(min = 2, max = 100,
            message = "Department name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Department head is required")
    @Size(min = 3, max = 100,
            message = "Department head name must be between 3 and 100 characters")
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