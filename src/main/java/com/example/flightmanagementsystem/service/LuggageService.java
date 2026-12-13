package com.example.flightmanagementsystem.service;

import com.example.flightmanagementsystem.model.*;
import com.example.flightmanagementsystem.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.time.*;

import static com.example.flightmanagementsystem.model.Luggage.Status.LOADED;

@Service
public class LuggageService {
    private final CrudRepository<Luggage, String> luggageRepository;
    private final CrudRepository<Ticket, String> ticketRepository;
    private final CrudRepository<Flight, String> flightRepository;

    public LuggageService(CrudRepository<Luggage, String> luggageRepository, CrudRepository<Ticket, String> ticketRepository, CrudRepository<Flight, String> flightRepository) {
        this.luggageRepository = luggageRepository;
        this.ticketRepository = ticketRepository;
        this.flightRepository = flightRepository;
    }

    public Luggage registerLuggage(String ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));
        Luggage luggage = new Luggage(UUID.randomUUID().toString(), ticketId, Luggage.Status.CHECKED_IN);
        luggageRepository.save(luggage);
        ticket.addLuggage(luggage);
        return luggage;
    }

    public Luggage updateStatus(String luggageId, Luggage.Status newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        Luggage luggage = getLuggageById(luggageId);
        if (luggage.getStatus() == newStatus) {
            return luggage;
        }
        if (!luggage.getStatus().canChangeTo(newStatus)) {
            throw new IllegalStateException(
                "Invalid transition: " + luggage.getStatus() + " -> " + newStatus);
        }
        luggage.setStatus(newStatus);
        return luggageRepository.save(luggage);
    }

    public void deleteLuggage(String id) {
        Luggage luggage = getLuggageById(id);
        Ticket ticket = ticketRepository.findById(luggage.getTicketId()).orElse(null);
        boolean flightOver = ticket != null && flightRepository.findById(ticket.getFlightId())
                .map(f -> f.getDepartureTime().isBefore(LocalDateTime.now())).orElse(false);
        // loaded luggage is on the plane: it can only be deleted once the flight has departed
        if (luggage.getStatus() == LOADED && !flightOver) {
            throw new IllegalStateException("Loaded luggage cannot be deleted before the flight has departed");
        }
        ticketRepository.findById(luggage.getTicketId())
            .ifPresent(ticket_ -> ticket_.removeLuggage(luggage));
        luggageRepository.deleteById(id);
    }

    public List<Luggage> getAllLuggage() {
        return luggageRepository.findAll();
    }

    public Luggage getLuggageById(String id) {
        return luggageRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Luggage not found: " + id));
    }
}
