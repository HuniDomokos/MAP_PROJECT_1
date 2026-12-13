package com.example.flightmanagementsystem.service;

import com.example.flightmanagementsystem.model.*;
import com.example.flightmanagementsystem.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.time.*;

@Service
public class AirplaneService {
    private final CrudRepository<Airplane, String> airplaneRepository;
    private final FlightService flightService;

    public AirplaneService(CrudRepository<Airplane, String> airplaneRepository, FlightService flightService) {
        this.airplaneRepository = airplaneRepository;
        this.flightService = flightService;
    }

    public Airplane createAirplane(int number, int capacity) {
        validate(capacity);
        Airplane airplane = new Airplane(UUID.randomUUID().toString(), number, capacity);
        return airplaneRepository.save(airplane);
    }

    public List<Airplane> getAllAirplanes() {
        return airplaneRepository.findAll();
    }

    public Airplane getAirplaneById(String id) {
        return airplaneRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Airplane not found: " + id));
    }

    public Airplane updateAirplane(String id, int number, int capacity) {
        validate(capacity);
        Airplane airplane = getAirplaneById(id);
        for (Flight flight : airplane.getFlights()) {
            if (flight.getTickets().size() > capacity) {
                throw new IllegalStateException(
                    "Capacity is smaller than the tickets already booked on flight " + flight.getName());
            }
        }
        airplane.setNumber(number);
        airplane.setCapacity(capacity);
        return airplaneRepository.save(airplane);
    }

    public void deleteAirplane(String id) {
        Airplane airplane = getAirplaneById(id);
        // flights that have already departed are deleted together with the airplane
        LocalDateTime now = LocalDateTime.now();
        if (airplane.getFlights().stream().anyMatch(f -> !f.getDepartureTime().isBefore(now))) {
            throw new IllegalStateException("Airplane still has flights that have not departed yet");
        }
        // copy, because deleting a flight removes it from the airplane's own list
        new ArrayList<>(airplane.getFlights()).forEach(f -> flightService.deleteFlight(f.getId()));
        airplaneRepository.deleteById(id);
    }

    private void validate(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
    }
}
