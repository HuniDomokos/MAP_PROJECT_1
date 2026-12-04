package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.Airplane;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class AirplaneSqlRepository implements CrudRepository<Airplane, String> {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Airplane> rowMapper = (rs, rowNum) -> new Airplane(
            rs.getString("id"),
            rs.getInt("number"),
            rs.getInt("capacity")
    );

    public AirplaneSqlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Airplane save(Airplane entity) {
        String sql = """
                INSERT INTO airplanes (id, number, capacity)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE number = VALUES(number), capacity = VALUES(capacity)
                """;
        jdbcTemplate.update(sql, entity.getId(), entity.getNumber(), entity.getCapacity());
        return entity;
    }

    @Override
    public Optional<Airplane> findById(String id) {
        List<Airplane> results = jdbcTemplate.query(
                "SELECT id, number, capacity FROM airplanes WHERE id = ?",
                rowMapper, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<Airplane> findAll() {
        return jdbcTemplate.query("SELECT id, number, capacity FROM airplanes", rowMapper);
    }

    @Override
    public boolean deleteById(String id) {
        return jdbcTemplate.update("DELETE FROM airplanes WHERE id = ?", id) > 0;
    }
}