package com.storify.config.multitenancy;

import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Hibernate DATABASE-per-tenant connection provider.
 * Delegates to {@link TenantDataSourceRegistry} to resolve the DataSource.
 */
@Component
public class StorifyMultiTenantConnectionProvider implements MultiTenantConnectionProvider<String> {

    private final TenantDataSourceRegistry registry;

    public StorifyMultiTenantConnectionProvider(TenantDataSourceRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        throw new SQLException("No default tenant connection — tenant must be set before querying");
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        if (connection != null) connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        if (tenantIdentifier == null) {
            throw new SQLException("Tenant identifier is null — cannot open connection");
        }
        return registry.getOrCreate(tenantIdentifier).getConnection();
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        if (connection != null) connection.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return false;
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        return null;
    }
}
