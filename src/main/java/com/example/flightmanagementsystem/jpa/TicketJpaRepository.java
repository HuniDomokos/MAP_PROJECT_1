package com.example.flightmanagementsystem.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketJpaRepository extends JpaRepository<TicketEntity, String> {
}
