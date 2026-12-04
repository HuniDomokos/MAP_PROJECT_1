package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Row of the staff table with staff_type = 'AIRPORT'. */
@Entity
@DiscriminatorValue("AIRPORT")
public class AirportEmployeeEntity extends StaffEntity {

    @Column(name = "designation")
    private String designation;

    @Column(name = "department")
    private String department;

    public AirportEmployeeEntity() {
    }

    public AirportEmployeeEntity(String id, String name, String designation, String department) {
        super(id, name);
        this.designation = designation;
        this.department = department;
    }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
