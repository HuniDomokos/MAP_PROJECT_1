package com.example.flightmanagementsystem.model;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Flight {
    private String id;

    @NotBlank(message = "Flight name is required")
    @Size(min = 2, max = 100, message = "Flight name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Notice board is required")
    private String noticeBoardId;

    @NotBlank(message = "Airplane is required")
    private String airplaneId;

    @NotNull(message = "Departure time is required")
    @Future(message = "Departure time must be in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime departureTime;

    private final List<Ticket> tickets = new ArrayList<>();
    private final List<FlightAssignment> flightAssignments = new ArrayList<>();

    public Flight() {
    }

    public Flight(String id, String name, String noticeBoardId, String airplaneId,
                  LocalDateTime departureTime) {
        this.id = id;
        this.name = name;
        this.noticeBoardId = noticeBoardId;
        this.airplaneId = airplaneId;
        this.departureTime = departureTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNoticeBoardId() {
        return noticeBoardId;
    }

    public void setNoticeBoardId(String noticeBoardId) {
        this.noticeBoardId = noticeBoardId;
    }

    public String getAirplaneId() {
        return airplaneId;
    }

    public void setAirplaneId(String airplaneId) {
        this.airplaneId = airplaneId;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
    }

    public void removeTicket(Ticket ticket) {
        tickets.remove(ticket);
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public List<FlightAssignment> getFlightAssignments() {
        return Collections.unmodifiableList(flightAssignments);
    }

    public void addFlightAssignment(FlightAssignment assignment) {
        flightAssignments.add(assignment);
    }

    public void removeFlightAssignment(FlightAssignment assignment) {
        flightAssignments.remove(assignment);
    }
}