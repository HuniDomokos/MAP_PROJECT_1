package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.Luggage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class LuggageSqlRepository implements CrudRepository<Luggage, String> {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Luggage> rowMapper = (rs, rowNum) -> new Luggage(
            rs.getString("id"),
            rs.getString("ticket_id"),
            Luggage.Status.valueOf(rs.getString("status"))
    );

    public LuggageSqlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Luggage save(Luggage entity) {
        String sql = """
                INSERT INTO luggage (id, ticket_id, status)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE ticket_id = VALUES(ticket_id), status = VALUES(status)
                """;
        jdbcTemplate.update(sql, entity.getId(), entity.getTicketId(), entity.getStatus().name());
        return entity;
    }

    @Override
    public Optional<Luggage> findById(String id) {
        List<Luggage> results = jdbcTemplate.query(
                "SELECT id, ticket_id, status FROM luggage WHERE id = ?",
                rowMapper, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<Luggage> findAll() {
        return jdbcTemplate.query("SELECT id, ticket_id, status FROM luggage", rowMapper);
    }

    @Override
    public boolean deleteById(String id) {
        return jdbcTemplate.update("DELETE FROM luggage WHERE id = ?", id) > 0;
    }
}