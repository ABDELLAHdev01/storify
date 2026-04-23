package com.storify;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * Storify — Multi-tenant SaaS.
 * DataSource auto-configuration is disabled because we configure two distinct
 * DataSources (master + multi-tenant) manually in config.multitenancy.
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class StorifyApplication {
    public static void main(String[] args) {
        SpringApplication.run(StorifyApplication.class, args);
    }
}
