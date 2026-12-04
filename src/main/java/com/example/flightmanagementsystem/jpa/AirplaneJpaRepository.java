package com.example.flightmanagementsystem.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AirplaneJpaRepository extends JpaRepository<AirplaneEntity, String> {
}
