package com.example.flightmanagementsystem.service;

import com.example.flightmanagementsystem.model.*;
import com.example.flightmanagementsystem.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.time.*;

@Service
public class PassengerService {
    private final CrudRepository<Passenger, String> passengerRepository;
    private final CrudRepository<Flight, String> flightRepository;
    private final TicketService ticketService;

    public PassengerService(CrudRepository<Passenger, String> passengerRepository,
                            CrudRepository<Flight, String> flightRepository,
                            TicketService ticketService) {
        this.passengerRepository = passengerRepository;
        this.flightRepository = flightRepository;
        this.ticketService = ticketService;
    }

    public Passenger createPassenger(String name, String currency, String email) {
        validate(name, email);
        Passenger passenger = new Passenger(UUID.randomUUID().toString(), name, currency, email);
        return passengerRepository.save(passenger);
    }

    public List<Passenger> getAllPassengers() {
        return passengerRepository.findAll();
    }

    public Passenger getPassengerById(String id) {
        return passengerRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Passenger not found: " + id));
    }

    public Passenger updatePassenger(String id, String name, String currency, String email) {
        validate(name, email);
        Passenger passenger = getPassengerById(id);
        passenger.setName(name);
        passenger.setCurrency(currency);
        passenger.setEmail(email);
        return passengerRepository.save(passenger);
    }

    public void deletePassenger(String id) {
        Passenger passenger = getPassengerById(id);
        // tickets for flights that have already departed are deleted together with the passenger
        LocalDateTime now = LocalDateTime.now();
        boolean upcoming = passenger.getTickets().stream().anyMatch(t ->
            flightRepository.findById(t.getFlightId())
                .map(f -> !f.getDepartureTime().isBefore(now))
                .orElse(false));
        if (upcoming) {
            throw new IllegalStateException("Passenger still has tickets for flights that have not departed yet");
        }
        // copy, because cancelling a ticket removes it from the passenger's own list
        new ArrayList<>(passenger.getTickets()).forEach(t -> ticketService.cancelTicket(t.getId()));
        passengerRepository.deleteById(id);
    }

    private void validate(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
    }
}
