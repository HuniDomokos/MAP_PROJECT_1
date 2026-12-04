package com.example.flightmanagementsystem.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FlightAssignmentJpaRepository extends JpaRepository<FlightAssignmentEntity, String> {
}
