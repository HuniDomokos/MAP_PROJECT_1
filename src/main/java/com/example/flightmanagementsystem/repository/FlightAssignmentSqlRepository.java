package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.FlightAssignment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class FlightAssignmentSqlRepository implements CrudRepository<FlightAssignment, String> {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<FlightAssignment> rowMapper = (rs, rowNum) -> new FlightAssignment(
            rs.getString("id"),
            rs.getString("flight_id"),
            rs.getString("staff_id")
    );

    public FlightAssignmentSqlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public FlightAssignment save(FlightAssignment entity) {
        String sql = """
                INSERT INTO flight_assignments (id, flight_id, staff_id)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE flight_id = VALUES(flight_id), staff_id = VALUES(staff_id)
                """;
        jdbcTemplate.update(sql, entity.getId(), entity.getFlightId(), entity.getStaffId());
        return entity;
    }

    @Override
    public Optional<FlightAssignment> findById(String id) {
        List<FlightAssignment> results = jdbcTemplate.query(
                "SELECT id, flight_id, staff_id FROM flight_assignments WHERE id = ?",
                rowMapper, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<FlightAssignment> findAll() {
        return jdbcTemplate.query("SELECT id, flight_id, staff_id FROM flight_assignments", rowMapper);
    }

    @Override
    public boolean deleteById(String id) {
        return jdbcTemplate.update("DELETE FROM flight_assignments WHERE id = ?", id) > 0;
    }
}