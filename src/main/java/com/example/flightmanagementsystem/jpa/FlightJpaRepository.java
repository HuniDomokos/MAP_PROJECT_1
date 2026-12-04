package com.example.flightmanagementsystem.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FlightJpaRepository extends JpaRepository<FlightEntity, String> {
}
