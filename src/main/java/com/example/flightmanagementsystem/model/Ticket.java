package com.example.flightmanagementsystem.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ticket {
    private String id;

    @NotBlank(message = "Passenger is required")
    private String passengerId;

    @NotBlank(message = "Flight is required")
    private String flightId;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private Double price;

    @NotBlank(message = "Seat number is required")
    @Size(min = 2, max = 10, message = "Seat number must be between 2 and 10 characters")
    private String seatNumber;

    private final List<Luggage> luggages = new ArrayList<>();

    public Ticket() {
    }

    public Ticket(String id, String passengerId, String flightId, double price, String seatNumber) {
        this.id = id;
        this.passengerId = passengerId;
        this.flightId = flightId;
        this.price = price;
        this.seatNumber = seatNumber;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(String passengerId) {
        this.passengerId = passengerId;
    }

    public String getFlightId() {
        return flightId;
    }

    public void setFlightId(String flightId) {
        this.flightId = flightId;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public List<Luggage> getLuggages() {
        return Collections.unmodifiableList(luggages);
    }

    public void addLuggage(Luggage luggage) {
        luggages.add(luggage);
    }

    public void removeLuggage(Luggage luggage) {
        luggages.remove(luggage);
    }
}