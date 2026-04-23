package com.storify.config.multitenancy;

import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Maintains a cache of DataSources, one per tenant DB.
 * Created lazily on first request for a tenant and after tenant provisioning.
 */
@Component
public class TenantDataSourceRegistry {

    private static final Logger log = LoggerFactory.getLogger(TenantDataSourceRegistry.class);

    private final Map<String, DataSource> dataSources = new ConcurrentHashMap<>();
    private final TenantDbProperties props;
    private final TenantLookupService tenantLookupService;

    public TenantDataSourceRegistry(TenantDbProperties props, TenantLookupService tenantLookupService) {
        this.props = props;
        this.tenantLookupService = tenantLookupService;
    }

    /**
     * Resolve (and cache) a DataSource for the given tenant subdomain.
     */
    public DataSource getOrCreate(String subdomain) {
        return dataSources.computeIfAbsent(subdomain, this::build);
    }

    /**
     * Build + migrate a new tenant DataSource. Exposed so provisioning can
     * register a newly created tenant immediately.
     */
    public DataSource register(String subdomain, String dbName) {
        DataSource ds = buildDataSource(dbName);
        migrate(ds);
        dataSources.put(subdomain, ds);
        return ds;
    }

    private DataSource build(String subdomain) {
        String dbName = tenantLookupService.findDbNameBySubdomain(subdomain)
                .orElseThrow(() -> new IllegalStateException("Unknown tenant: " + subdomain));
        log.info("Building DataSource for tenant '{}' -> db '{}'", subdomain, dbName);
        DataSource ds = buildDataSource(dbName);
        migrate(ds);
        return ds;
    }

    private DataSource buildDataSource(String dbName) {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(props.jdbcUrlForDb(dbName));
        ds.setUsername(props.getAdminUsername());
        ds.setPassword(props.getAdminPassword());
        ds.setDriverClassName("org.postgresql.Driver");
        ds.setPoolName("tenant-" + dbName);
        ds.setMaximumPoolSize(5);
        return ds;
    }

    private void migrate(DataSource ds) {
        Flyway.configure()
                .dataSource(ds)
                .locations(props.getMigrationsLocation())
                .baselineOnMigrate(true)
                .load()
                .migrate();
    }
}
