package com.example.springinventory.repository;

import com.example.springinventory.model.Product;
import com.example.springinventory.model.ProductForm;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Product> productMapper = (rs, rowNum) -> new Product(
            rs.getInt("id"),
            rs.getString("sku"),
            rs.getString("name"),
            rs.getString("unit"),
            rs.getBigDecimal("cost_price"),
            rs.getBigDecimal("sale_price"),
            rs.getInt("stock")
    );

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count() {
        Long count = jdbcTemplate.queryForObject("select count(*) from products", Long.class);
        return count == null ? 0 : count;
    }

    public List<Product> findAll(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return jdbcTemplate.query("select * from products order by id", productMapper);
        }
        String like = "%" + keyword.trim().toLowerCase() + "%";
        return jdbcTemplate.query(
                "select * from products where lower(sku) like ? or lower(name) like ? order by id",
                productMapper,
                like,
                like
        );
    }

    public Optional<Product> findById(int id) {
        List<Product> products = jdbcTemplate.query("select * from products where id = ?", productMapper, id);
        return products.stream().findFirst();
    }

    public Product create(ProductForm form) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "insert into products(sku, name, unit, cost_price, sale_price, stock) values(?, ?, ?, ?, ?, 0)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, form.sku());
            ps.setString(2, form.name());
            ps.setString(3, form.unit());
            ps.setBigDecimal(4, form.costPrice());
            ps.setBigDecimal(5, form.salePrice());
            return ps;
        }, keyHolder);
        return findById(keyHolder.getKey().intValue()).orElseThrow();
    }

    public Product update(int id, ProductForm form) {
        jdbcTemplate.update(
                "update products set sku = ?, name = ?, unit = ?, cost_price = ?, sale_price = ? where id = ?",
                form.sku(),
                form.name(),
                form.unit(),
                form.costPrice(),
                form.salePrice(),
                id
        );
        return findById(id).orElseThrow();
    }

    public void updateStock(int productId, int stock) {
        jdbcTemplate.update("update products set stock = ? where id = ?", stock, productId);
    }

    public void deleteById(int id) {
        jdbcTemplate.update("delete from products where id = ?", id);
    }
}
