package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Table "airplanes". One airplane has many flights. */
@Entity
@Table(name = "airplanes")
public class AirplaneEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "number", nullable = false)
    private int number;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    // inverse side: the foreign key lives in the flights table (FlightEntity.airplane)
    @OneToMany(mappedBy = "airplane")
    private List<FlightEntity> flights = new ArrayList<>();

    public AirplaneEntity() {
    }

    public AirplaneEntity(String id, int number, int capacity) {
        this.id = id;
        this.number = number;
        this.capacity = capacity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public List<FlightEntity> getFlights() { return flights; }
    public void setFlights(List<FlightEntity> flights) { this.flights = flights; }
}
