package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class RepositoryConfig {

    @Bean
    public CrudRepository<Airplane, String> airplaneRepository(JdbcTemplate jdbcTemplate) {
        return new AirplaneSqlRepository(jdbcTemplate);
    }

    @Bean
    public CrudRepository<Passenger, String> passengerRepository(JdbcTemplate jdbcTemplate) {
        return new PassengerSqlRepository(jdbcTemplate);
    }

    @Bean
    public CrudRepository<NoticeBoard, String> noticeBoardRepository(JdbcTemplate jdbcTemplate) {
        return new NoticeBoardSqlRepository(jdbcTemplate);
    }

    @Bean
    public CrudRepository<Flight, String> flightRepository(JdbcTemplate jdbcTemplate) {
        return new FlightSqlRepository(jdbcTemplate);
    }

    @Bean
    public CrudRepository<Ticket, String> ticketRepository(JdbcTemplate jdbcTemplate) {
        return new TicketSqlRepository(jdbcTemplate);
    }

    @Bean
    public CrudRepository<Luggage, String> luggageRepository(JdbcTemplate jdbcTemplate) {
        return new LuggageSqlRepository(jdbcTemplate);
    }

    @Bean
    public CrudRepository<Staff, String> staffRepository(JdbcTemplate jdbcTemplate) {
        return new StaffSqlRepository(jdbcTemplate);
    }

    @Bean
    public CrudRepository<FlightAssignment, String> flightAssignmentRepository(JdbcTemplate jdbcTemplate) {
        return new FlightAssignmentSqlRepository(jdbcTemplate);
    }
}