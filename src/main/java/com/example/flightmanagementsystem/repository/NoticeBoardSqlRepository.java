package com.example.flightmanagementsystem.repository;

import com.example.flightmanagementsystem.model.NoticeBoard;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public class NoticeBoardSqlRepository implements CrudRepository<NoticeBoard, String> {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<NoticeBoard> rowMapper = (rs, rowNum) -> new NoticeBoard(
            rs.getString("id"),
            rs.getDate("board_date").toLocalDate()
    );

    public NoticeBoardSqlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public NoticeBoard save(NoticeBoard entity) {
        String sql = """
                INSERT INTO notice_boards (id, board_date)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE board_date = VALUES(board_date)
                """;
        jdbcTemplate.update(sql, entity.getId(), Date.valueOf(entity.getDate()));
        return entity;
    }

    @Override
    public Optional<NoticeBoard> findById(String id) {
        List<NoticeBoard> results = jdbcTemplate.query(
                "SELECT id, board_date FROM notice_boards WHERE id = ?",
                rowMapper, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<NoticeBoard> findAll() {
        return jdbcTemplate.query("SELECT id, board_date FROM notice_boards", rowMapper);
    }

    @Override
    public boolean deleteById(String id) {
        return jdbcTemplate.update("DELETE FROM notice_boards WHERE id = ?", id) > 0;
    }
}