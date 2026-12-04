package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.Passenger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class PassengerSqlRepository implements CrudRepository<Passenger, String> {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Passenger> rowMapper = (rs, rowNum) -> new Passenger(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("currency"),
            rs.getString("email")
    );

    public PassengerSqlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Passenger save(Passenger entity) {
        String sql = """
                INSERT INTO passengers (id, name, currency, email)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE name = VALUES(name), currency = VALUES(currency), email = VALUES(email)
                """;
        jdbcTemplate.update(sql, entity.getId(), entity.getName(), entity.getCurrency(), entity.getEmail());
        return entity;
    }

    @Override
    public Optional<Passenger> findById(String id) {
        List<Passenger> results = jdbcTemplate.query(
                "SELECT id, name, currency, email FROM passengers WHERE id = ?",
                rowMapper, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<Passenger> findAll() {
        return jdbcTemplate.query("SELECT id, name, currency, email FROM passengers", rowMapper);
    }

    @Override
    public boolean deleteById(String id) {
        return jdbcTemplate.update("DELETE FROM passengers WHERE id = ?", id) > 0;
    }
}