package com.example.flightmanagementsystem.service;

import com.example.flightmanagementsystem.model.*;
import com.example.flightmanagementsystem.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.time.*;

@Service
public class FlightService {
    private final CrudRepository<Flight, String> flightRepository;
    private final CrudRepository<Airplane, String> airplaneRepository;
    private final CrudRepository<NoticeBoard, String> noticeBoardRepository;
    private final TicketService ticketService;
    private final FlightAssignmentService assignmentService;

    public FlightService(CrudRepository<Flight, String> flightRepository,
                             CrudRepository<Airplane, String> airplaneRepository,
                             CrudRepository<NoticeBoard, String> noticeBoardRepository,
                             TicketService ticketService,
                             FlightAssignmentService assignmentService) {
        this.flightRepository = flightRepository;
        this.airplaneRepository = airplaneRepository;
        this.noticeBoardRepository = noticeBoardRepository;
        this.ticketService = ticketService;
        this.assignmentService = assignmentService;
    }

    public Flight createFlight(String name, String airplaneId, String noticeBoardId, LocalDateTime departureTime) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time must not be null");
        } else if (departureTime.isBefore(LocalDate.now().atStartOfDay())) {
            throw new IllegalArgumentException("DepartureTime cannot be in the past");
        }
        Airplane airplane = airplaneRepository.findById(airplaneId)
            .orElseThrow(() -> new IllegalArgumentException("Airplane not found: " + airplaneId));
        NoticeBoard board = noticeBoardRepository.findById(noticeBoardId)
            .orElseThrow(() -> new IllegalArgumentException("Notice board not found: " + noticeBoardId));

        if (!departureTime.toLocalDate().equals(board.getDate())) {
            throw new IllegalArgumentException("Departure date must match the notice board date");
        }
        Flight flight = new Flight(UUID.randomUUID().toString(), name, noticeBoardId, airplaneId, departureTime);
        flightRepository.save(flight);
        airplane.addFlight(flight);
        board.addFlight(flight);
        return flight;
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public Flight getFlightById(String id) {
        return flightRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Flight not found: " + id));
    }

    public Flight updateFlight(String id, String name, String airplaneId, String noticeBoardId,
                               LocalDateTime departureTime) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time must not be null");
        }
        Flight flight = getFlightById(id);
        // a flight that is still to come cannot be moved into the past (old flights stay editable)
        LocalDateTime now = LocalDateTime.now();
        if (departureTime.isBefore(now) && !flight.getDepartureTime().isBefore(now)) {
            throw new IllegalArgumentException("A flight that has not departed yet cannot be moved into the past");
        }
        Airplane airplane = airplaneRepository.findById(airplaneId)
            .orElseThrow(() -> new IllegalArgumentException("Airplane not found: " + airplaneId));
        NoticeBoard board = noticeBoardRepository.findById(noticeBoardId)
            .orElseThrow(() -> new IllegalArgumentException("Notice board not found: " + noticeBoardId));

        if (!departureTime.toLocalDate().equals(board.getDate())) {
            throw new IllegalArgumentException("Departure date must match the notice board date");
        }
        if (flight.getTickets().size() > airplane.getCapacity()) {
            throw new IllegalStateException("Airplane is too small for the tickets already booked on this flight");
        }

        // keep the in-memory relation lists in sync when the references change
        if (!flight.getAirplaneId().equals(airplaneId)) {
            airplaneRepository.findById(flight.getAirplaneId()).ifPresent(a -> a.removeFlight(flight));
            airplane.addFlight(flight);
        }
        if (!flight.getNoticeBoardId().equals(noticeBoardId)) {
            noticeBoardRepository.findById(flight.getNoticeBoardId()).ifPresent(b -> b.removeFlight(flight));
            board.addFlight(flight);
        }
        flight.setName(name);
        flight.setAirplaneId(airplaneId);
        flight.setNoticeBoardId(noticeBoardId);
        flight.setDepartureTime(departureTime);
        return flightRepository.save(flight);
    }

    public void deleteFlight(String id) {
        Flight flight = getFlightById(id);
        if (!flight.getTickets().isEmpty() || !flight.getFlightAssignments().isEmpty()) {
            // a flight that has already departed is deleted together with everything that belongs to it
            if (!flight.getDepartureTime().isBefore(LocalDateTime.now())) {
                throw new IllegalStateException("Flight still has tickets or staff assignments "
                    + "(only flights that have already departed can be deleted together with them)");
            }
            // copies, because cancelling a ticket removes it from the flight's own list
            new ArrayList<>(flight.getTickets()).forEach(t -> ticketService.cancelTicket(t.getId()));
            new ArrayList<>(flight.getFlightAssignments()).forEach(a -> assignmentService.removeAssignment(a.getId()));
        }
        airplaneRepository.findById(flight.getAirplaneId()).ifPresent(a -> a.removeFlight(flight));
        noticeBoardRepository.findById(flight.getNoticeBoardId()).ifPresent(b -> b.removeFlight(flight));
        flightRepository.deleteById(id);
    }
}
