package com.example.flightmanagementsystem.model;

import jakarta.validation.constraints.NotBlank;

public class FlightAssignment {
    private String id;

    @NotBlank(message = "Flight is required")
    private String flightId;

    @NotBlank(message = "Staff member is required")
    private String staffId;

    public FlightAssignment() {
    }

    public FlightAssignment(String id, String flightId, String staffId) {
        this.id = id;
        this.flightId = flightId;
        this.staffId = staffId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFlightId() {
        return flightId;
    }

    public void setFlightId(String flightId) {
        this.flightId = flightId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }
}