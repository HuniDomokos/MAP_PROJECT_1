package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table "flight_assignments": links one staff member to one flight. */
@Entity
@Table(name = "flight_assignments")
public class FlightAssignmentEntity {

    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private FlightEntity flight;

    @ManyToOne(optional = false)
    @JoinColumn(name = "staff_id", nullable = false)
    private StaffEntity staff;

    public FlightAssignmentEntity() {
    }

    public FlightAssignmentEntity(String id, FlightEntity flight, StaffEntity staff) {
        this.id = id;
        this.flight = flight;
        this.staff = staff;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public FlightEntity getFlight() { return flight; }
    public void setFlight(FlightEntity flight) { this.flight = flight; }
    public StaffEntity getStaff() { return staff; }
    public void setStaff(StaffEntity staff) { this.staff = staff; }
}
