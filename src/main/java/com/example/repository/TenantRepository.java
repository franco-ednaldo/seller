package com.example.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TenantRepository {

    private final JdbcTemplate jdbcTemplate;

    public TenantRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsActiveBySubdomain(String subdomain) {
        Integer result = jdbcTemplate.query(
                "select 1 from public.tenants where subdomain = ? and active = true",
                ps -> ps.setString(1, subdomain),
                rs -> rs.next() ? 1 : null
        );
        return result != null;
    }
}
