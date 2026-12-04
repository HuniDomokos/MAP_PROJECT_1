package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.AirlineEmployee;
import com.example.flightmanagementsystem.model.AirportEmployee;
import com.example.flightmanagementsystem.model.Staff;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class StaffSqlRepository implements CrudRepository<Staff, String> {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Staff> rowMapper = (rs, rowNum) -> {
        String type = rs.getString("staff_type");
        if ("AIRLINE".equals(type)) {
            return new AirlineEmployee(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("role")
            );
        } else {
            return new AirportEmployee(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("designation"),
                    rs.getString("department")
            );
        }
    };

    public StaffSqlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Staff save(Staff entity) {
        String sql = """
                INSERT INTO staff (id, staff_type, name, role, designation, department)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    staff_type = VALUES(staff_type),
                    name = VALUES(name),
                    role = VALUES(role),
                    designation = VALUES(designation),
                    department = VALUES(department)
                """;
        if (entity instanceof AirlineEmployee airline) {
            jdbcTemplate.update(sql, airline.getId(), "AIRLINE", airline.getName(), airline.getRole(), null, null);
        } else if (entity instanceof AirportEmployee airport) {
            jdbcTemplate.update(sql, airport.getId(), "AIRPORT", airport.getName(), null, airport.getDesignation(), airport.getDepartment());
        }
        return entity;
    }

    @Override
    public Optional<Staff> findById(String id) {
        List<Staff> results = jdbcTemplate.query(
                "SELECT id, staff_type, name, role, designation, department FROM staff WHERE id = ?",
                rowMapper, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<Staff> findAll() {
        return jdbcTemplate.query(
                "SELECT id, staff_type, name, role, designation, department FROM staff",
                rowMapper
        );
    }

    @Override
    public boolean deleteById(String id) {
        return jdbcTemplate.update("DELETE FROM staff WHERE id = ?", id) > 0;
    }
}