package com.storify.config.multitenancy;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

/**
 * Tiny helper that looks up tenant metadata from the master DB,
 * avoiding a circular dependency with JPA (which itself depends on multi-tenancy beans).
 * Uses raw JDBC against the master DataSource.
 */
@Service
public class TenantLookupService {

    private final JdbcTemplate masterJdbc;

    public TenantLookupService(@org.springframework.beans.factory.annotation.Qualifier("masterDataSource") DataSource masterDataSource) {
        this.masterJdbc = new JdbcTemplate(masterDataSource);
    }

    public Optional<String> findDbNameBySubdomain(String subdomain) {
        List<String> rows = masterJdbc.query(
                "SELECT db_name FROM tenants WHERE subdomain = ?",
                (rs, i) -> rs.getString(1),
                subdomain);
        return rows.stream().findFirst();
    }

    public boolean exists(String subdomain) {
        Integer c = masterJdbc.queryForObject(
                "SELECT COUNT(*) FROM tenants WHERE subdomain = ?",
                Integer.class, subdomain);
        return c != null && c > 0;
    }
}
