package com.storify.config.multitenancy;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

/**
 * Placeholder DataSource used only to satisfy {@link org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder}.
 * All real connections come from {@link StorifyMultiTenantConnectionProvider}.
 */
class NoOpDataSource implements DataSource {
    @Override public Connection getConnection() throws SQLException {
        throw new SQLException("NoOpDataSource — tenant connections are provided by MultiTenantConnectionProvider");
    }
    @Override public Connection getConnection(String u, String p) throws SQLException { return getConnection(); }
    @Override public PrintWriter getLogWriter() { return null; }
    @Override public void setLogWriter(PrintWriter out) {}
    @Override public void setLoginTimeout(int seconds) {}
    @Override public int getLoginTimeout() { return 0; }
    @Override public Logger getParentLogger() throws SQLFeatureNotSupportedException { throw new SQLFeatureNotSupportedException(); }
    @Override public <T> T unwrap(Class<T> iface) { return null; }
    @Override public boolean isWrapperFor(Class<?> iface) { return false; }
}
