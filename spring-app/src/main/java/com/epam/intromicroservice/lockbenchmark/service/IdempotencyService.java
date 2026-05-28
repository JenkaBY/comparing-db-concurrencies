package com.epam.intromicroservice.lockbenchmark.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;

@Service
public class IdempotencyService {

    private final JdbcTemplate jdbcTemplate;

    public IdempotencyService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean registerIfAbsent(String idempotencyKey) {
        try {
            jdbcTemplate.update(
                    "insert into idempotency_keys (\"key\", created_at) values (?, ?)",
                    idempotencyKey,
                    Timestamp.from(Instant.now())
            );
            return true;
        } catch (DataIntegrityViolationException exception) {
            return false;
        }
    }
}

