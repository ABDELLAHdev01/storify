package com.storify.config.multitenancy;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds storify.tenant-db.* from application.yml
 */
@ConfigurationProperties(prefix = "storify.tenant-db")
public class TenantDbProperties {

    private String host = "localhost";
    private int port = 5432;
    private String adminUsername;
    private String adminPassword;
    private String dbPrefix = "db_";
    private String migrationsLocation = "classpath:db/migration/tenant";

    public String jdbcUrlForDb(String dbName) {
        return "jdbc:postgresql://" + host + ":" + port + "/" + dbName;
    }

    public String adminJdbcUrl() {
        // Connects to the default 'postgres' DB for CREATE DATABASE statements
        return "jdbc:postgresql://" + host + ":" + port + "/postgres";
    }

    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    public String getAdminUsername() { return adminUsername; }
    public void setAdminUsername(String adminUsername) { this.adminUsername = adminUsername; }
    public String getAdminPassword() { return adminPassword; }
    public void setAdminPassword(String adminPassword) { this.adminPassword = adminPassword; }
    public String getDbPrefix() { return dbPrefix; }
    public void setDbPrefix(String dbPrefix) { this.dbPrefix = dbPrefix; }
    public String getMigrationsLocation() { return migrationsLocation; }
    public void setMigrationsLocation(String migrationsLocation) { this.migrationsLocation = migrationsLocation; }
}
