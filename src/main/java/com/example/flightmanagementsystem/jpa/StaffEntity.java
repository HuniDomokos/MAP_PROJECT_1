package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Table "staff". Airline and airport employees share this one table; the column
 * staff_type tells them apart (AIRLINE / AIRPORT).
 */
@Entity
@Table(name = "staff")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "staff_type", length = 20)
public abstract class StaffEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @OneToMany(mappedBy = "staff")
    private List<FlightAssignmentEntity> assignments = new ArrayList<>();

    protected StaffEntity() {
    }

    protected StaffEntity(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<FlightAssignmentEntity> getAssignments() { return assignments; }
    public void setAssignments(List<FlightAssignmentEntity> assignments) { this.assignments = assignments; }
}
