package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.Ticket;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class TicketSqlRepository implements CrudRepository<Ticket, String> {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Ticket> rowMapper = (rs, rowNum) -> new Ticket(
            rs.getString("id"),
            rs.getString("passenger_id"),
            rs.getString("flight_id"),
            rs.getDouble("price"),
            rs.getString("seat_number")
    );

    public TicketSqlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Ticket save(Ticket entity) {
        String sql = """
                INSERT INTO tickets (id, passenger_id, flight_id, price, seat_number)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    passenger_id = VALUES(passenger_id),
                    flight_id = VALUES(flight_id),
                    price = VALUES(price),
                    seat_number = VALUES(seat_number)
                """;
        jdbcTemplate.update(sql,
                entity.getId(),
                entity.getPassengerId(),
                entity.getFlightId(),
                entity.getPrice(),
                entity.getSeatNumber()
        );
        return entity;
    }

    @Override
    public Optional<Ticket> findById(String id) {
        List<Ticket> results = jdbcTemplate.query(
                "SELECT id, passenger_id, flight_id, price, seat_number FROM tickets WHERE id = ?",
                rowMapper, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<Ticket> findAll() {
        return jdbcTemplate.query(
                "SELECT id, passenger_id, flight_id, price, seat_number FROM tickets",
                rowMapper
        );
    }

    @Override
    public boolean deleteById(String id) {
        return jdbcTemplate.update("DELETE FROM tickets WHERE id = ?", id) > 0;
    }
}