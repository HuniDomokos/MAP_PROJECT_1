package com.example.flightmanagementsystem.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PassengerJpaRepository extends JpaRepository<PassengerEntity, String> {
}
