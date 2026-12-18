package com.privatemail.privatemail_backend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/health/database")
    public String checkDatabase() {
        Integer result = jdbcTemplate.queryForObject(
                "SELECT 1", Integer.class
        );

        return result != null && result == 1
                ? "PrivateMail database connection successful"
                : "Database connection failed";
    }
}

