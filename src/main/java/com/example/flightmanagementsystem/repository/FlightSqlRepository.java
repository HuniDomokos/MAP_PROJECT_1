package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.Flight;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class FlightSqlRepository implements CrudRepository<Flight, String> {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Flight> rowMapper = (rs, rowNum) -> new Flight(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("notice_board_id"),
            rs.getString("airplane_id"),
            rs.getTimestamp("departure_time").toLocalDateTime()
    );

    public FlightSqlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Flight save(Flight entity) {
        String sql = """
                INSERT INTO flights (id, name, notice_board_id, airplane_id, departure_time)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    name = VALUES(name),
                    notice_board_id = VALUES(notice_board_id),
                    airplane_id = VALUES(airplane_id),
                    departure_time = VALUES(departure_time)
                """;
        jdbcTemplate.update(sql,
                entity.getId(),
                entity.getName(),
                entity.getNoticeBoardId(),
                entity.getAirplaneId(),
                Timestamp.valueOf(entity.getDepartureTime())
        );
        return entity;
    }

    @Override
    public Optional<Flight> findById(String id) {
        List<Flight> results = jdbcTemplate.query(
                "SELECT id, name, notice_board_id, airplane_id, departure_time FROM flights WHERE id = ?",
                rowMapper, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<Flight> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, notice_board_id, airplane_id, departure_time FROM flights",
                rowMapper
        );
    }

    @Override
    public boolean deleteById(String id) {
        return jdbcTemplate.update("DELETE FROM flights WHERE id = ?", id) > 0;
    }
}