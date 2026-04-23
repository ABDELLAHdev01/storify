package com.storify.provisioning;

import com.storify.config.multitenancy.TenantDataSourceRegistry;
import com.storify.config.multitenancy.TenantDbProperties;
import com.storify.entity.master.TenantEntity;
import com.storify.entity.master.UserEntity;
import com.storify.exception.BadRequestException;
import com.storify.repository.master.TenantRepository;
import com.storify.repository.master.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * TenantProvisioningService — per TENANT PROVISIONING SYSTEM doc:
 *   1. Save tenant in main DB
 *   2. CREATE DATABASE db_<subdomain>
 *   3. Run Flyway migrations on new DB (done inside TenantDataSourceRegistry.register)
 *   4. Create default admin user (in main DB)
 */
@Service
public class TenantProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(TenantProvisioningService.class);

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantDbProperties tenantDbProps;
    private final TenantDataSourceRegistry registry;

    public TenantProvisioningService(TenantRepository tenantRepository,
                                     UserRepository userRepository,
                                     PasswordEncoder passwordEncoder,
                                     TenantDbProperties tenantDbProps,
                                     TenantDataSourceRegistry registry) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tenantDbProps = tenantDbProps;
        this.registry = registry;
    }

    @Transactional("masterTransactionManager")
    public TenantEntity createTenant(String businessName, String subdomain, String adminEmail, String adminPassword) {
        String sub = subdomain.toLowerCase();
        if (tenantRepository.existsBySubdomain(sub)) {
            throw new BadRequestException("Subdomain already taken: " + sub);
        }
        String dbName = tenantDbProps.getDbPrefix() + sub;

        // 1. Create physical DB (must happen BEFORE Flyway runs on it)
        createDatabase(dbName);

        // 2. Save tenant row
        TenantEntity t = new TenantEntity();
        t.setName(businessName);
        t.setSubdomain(sub);
        t.setDbName(dbName);
        tenantRepository.save(t);

        // 3. Register DataSource + run tenant migrations
        registry.register(sub, dbName);

        // 4. Create admin user (scoped by tenant_id in main DB)
        UserEntity admin = new UserEntity();
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole("ADMIN");
        admin.setTenantId(t.getId());
        userRepository.save(admin);

        log.info("Provisioned tenant '{}' (db={}), admin={}", sub, dbName, adminEmail);
        return t;
    }

    private void createDatabase(String dbName) {
        // Connect to 'postgres' DB with admin creds to issue CREATE DATABASE
        DriverManagerDataSource ds = new DriverManagerDataSource(
                tenantDbProps.adminJdbcUrl(),
                tenantDbProps.getAdminUsername(),
                tenantDbProps.getAdminPassword());
        ds.setDriverClassName("org.postgresql.Driver");
        JdbcTemplate jdbc = new JdbcTemplate(ds);

        // Safe identifier: validated by controller-level regex but double-check
        if (!dbName.matches("^[a-z0-9_]+$")) {
            throw new BadRequestException("Invalid db name: " + dbName);
        }
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM pg_database WHERE datname = ?",
                Integer.class, dbName);
        if (count != null && count > 0) {
            log.warn("Database {} already exists — reusing", dbName);
            return;
        }
        jdbc.execute("CREATE DATABASE " + dbName);
    }
}
