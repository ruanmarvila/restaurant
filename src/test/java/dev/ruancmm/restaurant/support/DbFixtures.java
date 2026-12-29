package dev.ruancmm.restaurant.support;

import java.math.BigDecimal;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;

@TestComponent
public class DbFixtures {

    private final JdbcTemplate jdbc;

    public DbFixtures(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long table(int number) {
        return jdbc.queryForObject("""
            INSERT INTO restaurant_tables (number, capacity, status)
            VALUES (?, 4, 'FREE')
            RETURNING id
            """, Long.class, number);
    }

    public long category(String name) {
        return jdbc.queryForObject("""
            INSERT INTO product_categories (name, active)
            VALUES (?, true)
            RETURNING id
            """, Long.class, name);
    }

    public long product(long categoryId, String name, BigDecimal price) {
        return jdbc.queryForObject("""
            INSERT INTO products (category_id, name, price, available, preparation_time_minutes)
            VALUES (?, ?, ?, true, 10)
            RETURNING id
            """, Long.class, categoryId, name, price);
    }
}