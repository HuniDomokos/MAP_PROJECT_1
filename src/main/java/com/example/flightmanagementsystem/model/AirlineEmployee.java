package com.example.flightmanagementsystem.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AirlineEmployee extends Staff {
    @NotBlank(message = "Role is required")
    @Size(min = 2, max = 100, message = "Role must be between 2 and 100 characters")
    private String role;

    private final List<FlightAssignment> assignments = new ArrayList<>();

    public AirlineEmployee() {
    }

    public AirlineEmployee(String id, String name, String role) {
        super(id, name);
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public List<FlightAssignment> getAssignments() {
        return Collections.unmodifiableList(assignments);
    }

    public void addAssignment(FlightAssignment assignment) {
        assignments.add(assignment);
    }

    public void removeAssignment(FlightAssignment assignment) {
        assignments.remove(assignment);
    }
}