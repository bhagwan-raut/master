package com.bhagwan.ems.employee.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public class Employee {

    private int id;
    private String name;
    private String department;
    private double salary;

    // No-arg constructor: Jackson creates the object with this and then calls
    // the setters, so a POST body without "id" works (the service assigns it).
    public Employee() {
    }

    // Used in code (seed data). DISABLED stops Jackson from using it for JSON:
    // otherwise a missing "id" becomes null, which cannot go into an int.
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    public Employee(int id, String name, String department, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
}