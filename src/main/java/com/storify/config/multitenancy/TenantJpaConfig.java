package com.storify.config.multitenancy;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.MultiTenancySettings;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.HashMap;
import java.util.Map;

/**
 * JPA config for TENANT DBs (database-per-tenant via Hibernate multi-tenancy).
 * The DataSource is resolved at runtime by {@link StorifyMultiTenantConnectionProvider}
 * based on {@link TenantContext}.
 */
@Configuration
@EnableJpaRepositories(
        basePackages = "com.storify.repository.tenant",
        entityManagerFactoryRef = "tenantEntityManagerFactory",
        transactionManagerRef = "tenantTransactionManager"
)
public class TenantJpaConfig {

    @Bean(name = "tenantEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean tenantEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            StorifyMultiTenantConnectionProvider connectionProvider,
            CurrentTenantIdentifierResolverImpl tenantResolver) {

        Map<String, Object> props = new HashMap<>();
        props.put(MultiTenancySettings.MULTI_TENANT_CONNECTION_PROVIDER, connectionProvider);
        props.put(MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER, tenantResolver);
        props.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        // Schema is managed by Flyway per-tenant — JPA must not touch it
        props.put("hibernate.hbm2ddl.auto", "none");
        // Prevent Hibernate from opening a connection at bootstrap (no default DS exists)
        props.put("hibernate.boot.allow_jdbc_metadata_access", "false");
        props.put("hibernate.temp.use_jdbc_metadata_defaults", "false");

        return builder
                // DataSource is supplied per-tenant by the connection provider; we pass
                // null via a dummy by using the builder without a DataSource is not allowed,
                // so we pass a stub that Hibernate will ignore because multi-tenancy is set.
                .dataSource(new NoOpDataSource())
                .packages("com.storify.entity.tenant")
                .persistenceUnit("tenant")
                .properties(props)
                .build();
    }

    @Bean(name = "tenantTransactionManager")
    public PlatformTransactionManager tenantTransactionManager(
            @org.springframework.beans.factory.annotation.Qualifier("tenantEntityManagerFactory")
            EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
