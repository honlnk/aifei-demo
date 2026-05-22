package com.example.springinventory.repository;

import com.example.springinventory.model.StockRecord;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class StockRecordRepository {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<StockRecord> stockRecordMapper = (rs, rowNum) -> new StockRecord(
            rs.getInt("id"),
            rs.getInt("product_id"),
            rs.getString("type"),
            rs.getInt("quantity"),
            rs.getInt("stock_after"),
            rs.getString("remark"),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    public StockRecordRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public StockRecord create(int productId, String type, int quantity, int stockAfter, String remark) {
        LocalDateTime now = LocalDateTime.now();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "insert into stock_records(product_id, type, quantity, stock_after, remark, created_at) values(?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, productId);
            ps.setString(2, type);
            ps.setInt(3, quantity);
            ps.setInt(4, stockAfter);
            ps.setString(5, remark);
            ps.setTimestamp(6, Timestamp.valueOf(now));
            return ps;
        }, keyHolder);
        return findById(keyHolder.getKey().intValue());
    }

    public StockRecord findById(int id) {
        return jdbcTemplate.queryForObject("select * from stock_records where id = ?", stockRecordMapper, id);
    }

    public List<StockRecord> findAll(Integer productId) {
        if (productId == null) {
            return jdbcTemplate.query("select * from stock_records order by id", stockRecordMapper);
        }
        return jdbcTemplate.query(
                "select * from stock_records where product_id = ? order by id",
                stockRecordMapper,
                productId
        );
    }
}
