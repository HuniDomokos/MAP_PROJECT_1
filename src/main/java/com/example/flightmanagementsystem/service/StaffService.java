package com.example.flightmanagementsystem.service;

import com.example.flightmanagementsystem.model.*;
import com.example.flightmanagementsystem.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.time.*;

@Service
public class StaffService {
    private final CrudRepository<Staff, String> staffRepository;
    private final CrudRepository<FlightAssignment, String> flightAssignmentRepository;
    private final CrudRepository<Flight, String> flightRepository;
    private final FlightAssignmentService assignmentService;

    public StaffService(CrudRepository<Staff, String> staffRepository,
                        CrudRepository<FlightAssignment, String> flightAssignmentRepository,
                        CrudRepository<Flight, String> flightRepository,
                        FlightAssignmentService assignmentService) {
        this.staffRepository = staffRepository;
        this.flightAssignmentRepository = flightAssignmentRepository;
        this.flightRepository = flightRepository;
        this.assignmentService = assignmentService;
    }

    public AirlineEmployee createAirlineEmployee(String name, String role) {
        checkNotBlank(name, "Name");
        checkNotBlank(role, "Role");
        AirlineEmployee employee = new AirlineEmployee(UUID.randomUUID().toString(), name, role);
        staffRepository.save(employee);
        return employee;
    }

    public AirportEmployee createAirportEmployee(String name, String designation, String department) {
        checkNotBlank(name, "Name");
        AirportEmployee employee = new AirportEmployee(UUID.randomUUID().toString(), name, designation, department);
        staffRepository.save(employee);
        return employee;
    }

    public AirlineEmployee updateAirlineEmployee(String id, String name, String role) {
        checkNotBlank(name, "Name");
        checkNotBlank(role, "Role");
        if (!(getStaffById(id) instanceof AirlineEmployee employee)) {
            throw new IllegalArgumentException("Staff member is not an airline employee: " + id);
        }
        employee.setName(name);
        employee.setRole(role);
        staffRepository.save(employee);
        return employee;
    }

    public AirportEmployee updateAirportEmployee(String id, String name, String designation, String department) {
        checkNotBlank(name, "Name");
        if (!(getStaffById(id) instanceof AirportEmployee employee)) {
            throw new IllegalArgumentException("Staff member is not an airport employee: " + id);
        }
        employee.setName(name);
        employee.setDesignation(designation);
        employee.setDepartment(department);
        staffRepository.save(employee);
        return employee;
    }

    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    public Staff getStaffById(String id) {
        return staffRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Staff not found: " + id));
    }

    public void deleteStaff(String id) {
        Staff staff = getStaffById(id);
        List<FlightAssignment> assignments = flightAssignmentRepository.findAll().stream()
                .filter(a -> a.getStaffId().equals(id))
                .toList();
        // assignments to flights that have already departed are deleted together with the staff member
        LocalDateTime now = LocalDateTime.now();
        boolean upcoming = assignments.stream().anyMatch(a ->
                flightRepository.findById(a.getFlightId())
                        .map(f -> !f.getDepartureTime().isBefore(now))
                        .orElse(false));
        if (upcoming) {
            throw new IllegalStateException("Staff still has assignments to flights that have not departed yet");
        }
        assignments.forEach(a -> assignmentService.removeAssignment(a.getId()));
        staffRepository.deleteById(id);
    }

    private void checkNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
    }
}
