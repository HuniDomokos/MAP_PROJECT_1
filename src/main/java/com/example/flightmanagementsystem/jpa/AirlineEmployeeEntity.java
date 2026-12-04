package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Row of the staff table with staff_type = 'AIRLINE'. */
@Entity
@DiscriminatorValue("AIRLINE")
public class AirlineEmployeeEntity extends StaffEntity {

    @Column(name = "role")
    private String role;

    public AirlineEmployeeEntity() {
    }

    public AirlineEmployeeEntity(String id, String name, String role) {
        super(id, name);
        this.role = role;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
